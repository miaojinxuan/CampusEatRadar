package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.NutritionCalc;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.MealLogDTO;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.entity.DishNutrition;
import com.fugs.eat.entity.MealLog;
import com.fugs.eat.entity.UserNutritionProfile;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.DishNutritionMapper;
import com.fugs.eat.mapper.MealLogMapper;
import com.fugs.eat.mapper.UserNutritionProfileMapper;
import com.fugs.eat.service.MealLogService;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.vo.DailyNutritionVO;
import com.fugs.eat.vo.DayStatVO;
import com.fugs.eat.vo.MealLogVO;
import com.fugs.eat.vo.WeekNutritionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 记餐服务：按菜品营养快照记一餐，并汇总今日/近 7 天。
 * <p>
 * 规则：
 * <ul>
 *   <li>只记当天，日期由服务端决定；份数 0.25 的整数倍且 0.25~5；</li>
 *   <li>菜品必须存在且已录入营养，缺数据不按 0 千卡计；</li>
 *   <li>clientId 唯一键幂等，重复提交返回当天汇总；每人每天最多 60 次。</li>
 * </ul>
 * 依赖表：meal_log、dish、dish_nutrition、user_nutrition_profile。
 */
@Service
public class MealLogServiceImpl implements MealLogService {

    private static final DateTimeFormatter DATE = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter LABEL = DateTimeFormatter.ofPattern("MM-dd");
    private static final String[] MEAL_DESC = {"", "早餐", "午餐", "晚餐", "加餐"};
    private static final long DAY_MILLIS = 24L * 60 * 60 * 1000;
    private static final int DAILY_LOG_LIMIT = 60;

    /** 单机固定窗口限流；多实例部署需换 Redis。 */
    private final LocalCache<String, Integer> cache = new LocalCache<>();

    @Autowired
    private MealLogMapper mealLogMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private DishNutritionMapper nutritionMapper;

    @Autowired
    private UserNutritionProfileMapper profileMapper;

    @Autowired
    private TasteProfileService tasteProfileService;

    /** 指定日期汇总，默认今天；日期非法也回退今天，不向用户抛错。 */
    @Override
    public DailyNutritionVO day(Long userId, String date) {
        return buildDay(userId, parseDate(date));
    }

    /** 以 date 为结束日的 7 天趋势；数据库只返回有记录的日期，其余补 0。 */
    @Override
    public WeekNutritionVO week(Long userId, String date) {
        LocalDate end = parseDate(date);
        LocalDate start = end.minusDays(6);
        Map<String, DayStatVO> totals = new HashMap<>();
        for (DayStatVO row : mealLogMapper.selectDayTotals(userId, start.format(DATE), end.format(DATE))) {
            totals.put(row.getDate(), row);
        }
        UserNutritionProfile profile = profileMapper.selectByUserId(userId);
        int target = profile == null || profile.getTargetCalories() == null ? 0 : profile.getTargetCalories();

        List<DayStatVO> days = new ArrayList<>();
        int caloriesSum = 0;
        BigDecimal proteinSum = BigDecimal.ZERO;
        for (int i = 0; i < 7; i++) {
            LocalDate day = start.plusDays(i);
            DayStatVO row = totals.get(day.format(DATE));
            if (row == null) {
                row = new DayStatVO();
                row.setDate(day.format(DATE));
                row.setCalories(0);
                row.setProtein(BigDecimal.ZERO);
                row.setFat(BigDecimal.ZERO);
                row.setCarbs(BigDecimal.ZERO);
            }
            row.setLabel(day.format(LABEL));
            row.setTargetCalories(target);
            caloriesSum += row.getCalories() == null ? 0 : row.getCalories();
            proteinSum = proteinSum.add(row.getProtein() == null ? BigDecimal.ZERO : row.getProtein());
            days.add(row);
        }

        WeekNutritionVO vo = new WeekNutritionVO();
        vo.setStartDate(start.format(DATE));
        vo.setEndDate(end.format(DATE));
        vo.setTargetCalories(target);
        vo.setAverageCalories(Math.round(caloriesSum / 7f));
        vo.setAverageProtein(proteinSum.divide(new BigDecimal("7"), 1, RoundingMode.HALF_UP));
        vo.setDays(days);
        return vo;
    }

    /**
     * 记一餐。校验顺序：登录 → 限流 → 参数 → 幂等 → 菜品/营养 → 落库。
     * 营养快照 = 单份营养 × 份数；重复 clientId 直接返回当天汇总。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DailyNutritionVO log(MealLogDTO dto, Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        int count = cache.increment("nutrition:log:" + userId, DAY_MILLIS);
        if (count > DAILY_LOG_LIMIT) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天记餐次数已达上限（每天最多 " + DAILY_LOG_LIMIT + " 次）");
        }
        if (dto == null || dto.getDishId() == null) {
            throw new BusinessException("请选择菜品");
        }
        String clientId = trimToNull(dto.getClientId());
        if (clientId == null || clientId.length() < 8 || clientId.length() > 64) {
            throw new BusinessException("请求标识不合法，请刷新页面重试");
        }
        if (mealLogMapper.selectByClientId(userId, clientId) != null) {
            // 幂等命中：不重复写入，直接返回当天状态
            return buildDay(userId, LocalDate.now());
        }
        int mealType = dto.getMealType() == null ? 0 : dto.getMealType();
        if (mealType < 1 || mealType > 4) {
            throw new BusinessException("请选择餐次");
        }
        double servings = dto.getServings() == null ? 1.0 : dto.getServings().doubleValue();
        if (!NutritionCalc.validServings(servings)) {
            throw new BusinessException("份数需为 0.25 的整数倍，且在 0.25 ~ 5 之间");
        }
        Dish dish = dishMapper.selectById(dto.getDishId());
        if (dish == null || (dish.getStatus() != null && dish.getStatus() == 0)) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在或已下架");
        }
        DishNutrition nutrition = nutritionMapper.selectEntityByDishId(dish.getId());
        if (nutrition == null) {
            throw new BusinessException("这道菜还没有营养数据，暂时不能记餐");
        }

        MealLog log = new MealLog();
        log.setUserId(userId);
        log.setLogDate(LocalDate.now());
        log.setMealType(mealType);
        log.setDishId(dish.getId());
        log.setNameSnapshot(dish.getName());
        log.setServings(BigDecimal.valueOf(servings).setScale(2, RoundingMode.HALF_UP));
        log.setCaloriesKcal(NutritionCalc.scaleCalories(nutrition.getCaloriesKcal(), servings));
        log.setProteinG(NutritionCalc.scale(nutrition.getProteinG(), servings));
        log.setFatG(NutritionCalc.scale(nutrition.getFatG(), servings));
        log.setCarbsG(NutritionCalc.scale(nutrition.getCarbsG(), servings));
        log.setClientId(clientId);
        try {
            mealLogMapper.insert(log);
        } catch (DuplicateKeyException e) {
            // 并发重复提交：唯一键兜底，按幂等处理
        }
        tasteProfileService.markDirty(userId);
        return buildDay(userId, LocalDate.now());
    }

    /** 删除本人记录；0 行表示不存在或不属于当前用户。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public DailyNutritionVO delete(Long id, Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (id == null || mealLogMapper.deleteByIdAndUser(id, userId) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "记录不存在");
        }
        tasteProfileService.markDirty(userId);
        return buildDay(userId, LocalDate.now());
    }

    /** 汇总某日：列表 + 四大项求和 + 目标/剩余/百分比 + 常吃快捷。 */
    private DailyNutritionVO buildDay(Long userId, LocalDate date) {
        List<MealLogVO> meals = mealLogMapper.selectByUserAndDate(userId, date.format(DATE));
        int calories = 0;
        BigDecimal protein = BigDecimal.ZERO;
        BigDecimal fat = BigDecimal.ZERO;
        BigDecimal carbs = BigDecimal.ZERO;
        for (MealLogVO meal : meals) {
            meal.setMealTypeDesc(desc(meal.getMealType()));
            calories += meal.getCaloriesKcal() == null ? 0 : meal.getCaloriesKcal();
            protein = protein.add(meal.getProteinG() == null ? BigDecimal.ZERO : meal.getProteinG());
            fat = fat.add(meal.getFatG() == null ? BigDecimal.ZERO : meal.getFatG());
            carbs = carbs.add(meal.getCarbsG() == null ? BigDecimal.ZERO : meal.getCarbsG());
        }

        UserNutritionProfile profile = profileMapper.selectByUserId(userId);
        DailyNutritionVO vo = new DailyNutritionVO();
        vo.setDate(date.format(DATE));
        vo.setMeals(meals);
        vo.setQuick(mealLogMapper.selectRecentDishes(userId, 6));
        vo.setConsumedCalories(calories);
        vo.setConsumedProtein(protein.setScale(1, RoundingMode.HALF_UP));
        vo.setConsumedFat(fat.setScale(1, RoundingMode.HALF_UP));
        vo.setConsumedCarbs(carbs.setScale(1, RoundingMode.HALF_UP));
        if (profile != null && profile.getTargetCalories() != null && profile.getTargetCalories() > 0) {
            vo.setHasProfile(true);
            vo.setTargetCalories(profile.getTargetCalories());
            vo.setTargetProtein(profile.getTargetProtein());
            vo.setTargetFat(profile.getTargetFat());
            vo.setTargetCarbs(profile.getTargetCarbs());
            vo.setRemainingCalories(profile.getTargetCalories() - calories);
            vo.setPercent(Math.min(Math.round(calories * 100f / profile.getTargetCalories()), 999));
        } else {
            vo.setHasProfile(false);
            vo.setTargetCalories(0);
            vo.setTargetProtein(BigDecimal.ZERO);
            vo.setTargetFat(BigDecimal.ZERO);
            vo.setTargetCarbs(BigDecimal.ZERO);
            vo.setRemainingCalories(0);
            vo.setPercent(0);
        }
        return vo;
    }

    private String desc(Integer mealType) {
        if (mealType == null || mealType < 1 || mealType > 4) {
            return "";
        }
        return MEAL_DESC[mealType];
    }

    private LocalDate parseDate(String value) {
        String text = trimToNull(value);
        if (text == null) {
            return LocalDate.now();
        }
        try {
            return LocalDate.parse(text, DATE);
        } catch (DateTimeParseException e) {
            return LocalDate.now();
        }
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
