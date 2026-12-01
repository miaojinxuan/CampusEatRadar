package com.fugs.eat.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户营养档案与每日目标。
 * user_id 为主键，一人一条；目标值由 NutritionCalc 计算后落库。
 */
@Data
public class UserNutritionProfile {

    private Long userId;
    private Integer gender;
    private Integer birthYear;
    private Integer heightCm;
    private BigDecimal weightKg;
    private Integer activityLevel;
    private Integer goal;
    private Integer targetCalories;
    private BigDecimal targetProtein;
    private BigDecimal targetFat;
    private BigDecimal targetCarbs;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
