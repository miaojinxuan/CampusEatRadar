package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.NutritionCalc;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.NutritionProfileDTO;
import com.fugs.eat.entity.UserNutritionProfile;
import com.fugs.eat.mapper.UserNutritionProfileMapper;
import com.fugs.eat.service.NutritionProfileService;
import com.fugs.eat.vo.NutritionProfileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Year;

/**
 * 营养档案服务：校验身体数据 → NutritionCalc 计算目标 → 落库。
 * <p>
 * 目标热量由服务端计算，避免前端篡改；保存后重新读取并回显 BMR/TDEE。
 * 依赖表：user_nutrition_profile。
 */
@Service
public class NutritionProfileServiceImpl implements NutritionProfileService {

    private static final String[] ACTIVITY_DESC = {"久坐", "轻度活动", "中度活动", "高强度", "极高强度"};
    private static final String[] GOAL_DESC = {"减脂", "维持", "增肌"};

    @Autowired
    private UserNutritionProfileMapper profileMapper;

    /** 读取档案并计算 BMR/TDEE；未设置时返回 exists=false 的空对象。 */
    @Override
    public NutritionProfileVO view(Long userId) {
        UserNutritionProfile profile = userId == null ? null : profileMapper.selectByUserId(userId);
        if (profile == null) {
            return new NutritionProfileVO();
        }
        return toView(profile, true);
    }

    /**
     * 保存档案。规则：性别 1/2、出生年 1930~今年-10、身高 120~230、体重 30~250、
     * 活动 1~5、目标 1~3；目标热量不低于 BMR（由 NutritionCalc 保证）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public NutritionProfileVO save(NutritionProfileDTO dto, Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (dto == null) {
            throw new BusinessException("请填写身体档案");
        }
        int gender = dto.getGender() == null ? 0 : dto.getGender();
        if (gender != 1 && gender != 2) {
            throw new BusinessException("请选择性别");
        }
        int currentYear = Year.now().getValue();
        int birthYear = dto.getBirthYear() == null ? 0 : dto.getBirthYear();
        if (birthYear < 1930 || birthYear > currentYear - 10) {
            throw new BusinessException("出生年份需在 1930 ~ " + (currentYear - 10) + " 之间");
        }
        int height = dto.getHeightCm() == null ? 0 : dto.getHeightCm();
        if (height < 120 || height > 230) {
            throw new BusinessException("身高需在 120 ~ 230 cm 之间");
        }
        BigDecimal weight = dto.getWeightKg();
        if (weight == null || weight.compareTo(new BigDecimal("30")) < 0
                || weight.compareTo(new BigDecimal("250")) > 0) {
            throw new BusinessException("体重需在 30 ~ 250 kg 之间");
        }
        int activity = dto.getActivityLevel() == null ? 2 : dto.getActivityLevel();
        if (activity < 1 || activity > 5) {
            throw new BusinessException("请选择活动量");
        }
        int goal = dto.getGoal() == null ? 2 : dto.getGoal();
        if (goal < 1 || goal > 3) {
            throw new BusinessException("请选择目标");
        }

        int age = currentYear - birthYear;
        int bmr = NutritionCalc.bmr(gender, weight.doubleValue(), height, age);
        int tdee = NutritionCalc.tdee(bmr, activity);
        int target = NutritionCalc.targetCalories(bmr, tdee, goal);
        BigDecimal protein = NutritionCalc.proteinGrams(weight.doubleValue(), goal);
        BigDecimal fat = NutritionCalc.fatGrams(target, goal);
        BigDecimal carbs = NutritionCalc.carbsGrams(target, protein, fat);

        UserNutritionProfile profile = new UserNutritionProfile();
        profile.setUserId(userId);
        profile.setGender(gender);
        profile.setBirthYear(birthYear);
        profile.setHeightCm(height);
        profile.setWeightKg(weight);
        profile.setActivityLevel(activity);
        profile.setGoal(goal);
        profile.setTargetCalories(target);
        profile.setTargetProtein(protein);
        profile.setTargetFat(fat);
        profile.setTargetCarbs(carbs);
        profileMapper.upsert(profile);
        return view(userId);
    }

    private NutritionProfileVO toView(UserNutritionProfile profile, boolean exists) {
        NutritionProfileVO vo = new NutritionProfileVO();
        vo.setExists(exists);
        vo.setGender(profile.getGender());
        vo.setGenderDesc(profile.getGender() != null && profile.getGender() == 2 ? "女" : "男");
        vo.setBirthYear(profile.getBirthYear());
        int age = Year.now().getValue() - (profile.getBirthYear() == null ? 0 : profile.getBirthYear());
        vo.setAge(age);
        vo.setHeightCm(profile.getHeightCm());
        vo.setWeightKg(profile.getWeightKg());
        vo.setActivityLevel(profile.getActivityLevel());
        vo.setActivityDesc(desc(ACTIVITY_DESC, profile.getActivityLevel()));
        vo.setGoal(profile.getGoal());
        vo.setGoalDesc(desc(GOAL_DESC, profile.getGoal()));

        int bmr = NutritionCalc.bmr(profile.getGender() == null ? 1 : profile.getGender(),
                profile.getWeightKg() == null ? 0 : profile.getWeightKg().doubleValue(),
                profile.getHeightCm() == null ? 0 : profile.getHeightCm(), age);
        vo.setBmr(bmr);
        vo.setTdee(NutritionCalc.tdee(bmr, profile.getActivityLevel() == null ? 2 : profile.getActivityLevel()));
        vo.setTargetCalories(profile.getTargetCalories());
        if (profile.getTargetCalories() != null) {
            vo.setTargetCaloriesMin(NutritionCalc.rangeMin(profile.getTargetCalories()));
            vo.setTargetCaloriesMax(NutritionCalc.rangeMax(profile.getTargetCalories()));
        }
        vo.setTargetProtein(profile.getTargetProtein());
        vo.setTargetFat(profile.getTargetFat());
        vo.setTargetCarbs(profile.getTargetCarbs());
        return vo;
    }

    private String desc(String[] values, Integer code) {
        if (code == null || code < 1 || code > values.length) {
            return "";
        }
        return values[code - 1];
    }
}
