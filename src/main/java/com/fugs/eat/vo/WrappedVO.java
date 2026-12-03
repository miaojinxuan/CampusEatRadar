package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 干饭 Wrapped 出参：区间、核心指标、Top 列表与人格。
 * 所有数据只来自当前登录用户本人。
 */
@Data
public class WrappedVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String from;
    private String to;
    private boolean lowSample;

    private int mealCount;
    private int dishKinds;
    private int reviewCount;
    private int favoriteCount;
    private int pickCount;
    private int eatenCount;
    private int lateNightCount;
    private String latestMeal;

    private int avgCalories;
    private int avgProtein;
    private int calorieTarget;
    private int proteinTarget;
    private int calorieRate;
    private int proteinRate;
    private BigDecimal estimatedCost;

    private int currentStreak;
    private int longestStreak;
    private BigDecimal reviewAvg;
    private String personaName;

    private List<WrappedTopDishVO> topDishes;
    private List<WrappedTopCanteenVO> topCanteens;
}
