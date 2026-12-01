package com.fugs.eat.service;

import com.fugs.eat.dto.MealLogDTO;
import com.fugs.eat.vo.DailyNutritionVO;
import com.fugs.eat.vo.WeekNutritionVO;

/**
 * M12 记餐：一键记一餐、删除、按日/按周汇总。
 * 所有方法只允许操作当前登录用户自己的数据。
 */
public interface MealLogService {

    /** 指定日期汇总；date 为空取今天，格式非法也回退今天。 */
    DailyNutritionVO day(Long userId, String date);

    /** 以 date 为结束日的 7 天趋势，缺失日期补 0。 */
    WeekNutritionVO week(Long userId, String date);

    /** 记一餐：clientId 幂等、每日限流；营养数据缺失时拒绝。 */
    DailyNutritionVO log(MealLogDTO dto, Long userId);

    /** 删除本人记录并返回最新日汇总；记录不存在抛 404。 */
    DailyNutritionVO delete(Long id, Long userId);
}
