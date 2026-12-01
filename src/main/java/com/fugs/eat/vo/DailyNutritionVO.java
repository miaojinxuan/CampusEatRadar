package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 今日摄入汇总：目标、已摄入、剩余、三餐列表与快捷项。
 * hasProfile=false 时 target 字段为 0，页面引导先设置档案。
 */
@Data
public class DailyNutritionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String date;
    private boolean hasProfile;
    private Integer targetCalories;
    private BigDecimal targetProtein;
    private BigDecimal targetFat;
    private BigDecimal targetCarbs;

    private Integer consumedCalories;
    private BigDecimal consumedProtein;
    private BigDecimal consumedFat;
    private BigDecimal consumedCarbs;

    private Integer remainingCalories;
    /** 已摄入占目标百分比，超出目标可能大于 100。 */
    private Integer percent;

    private List<MealLogVO> meals;
    private List<QuickMealVO> quick;
}
