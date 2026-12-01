package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 档案回显：原始身体数据 + 服务端计算的 BMR/TDEE + 目标与 ±10% 区间。
 */
@Data
public class NutritionProfileVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private boolean exists;
    private Integer gender;
    private String genderDesc;
    private Integer birthYear;
    private Integer age;
    private Integer heightCm;
    private BigDecimal weightKg;
    private Integer activityLevel;
    private String activityDesc;
    private Integer goal;
    private String goalDesc;

    private Integer bmr;
    private Integer tdee;
    private Integer targetCalories;
    private Integer targetCaloriesMin;
    private Integer targetCaloriesMax;
    private BigDecimal targetProtein;
    private BigDecimal targetFat;
    private BigDecimal targetCarbs;
}
