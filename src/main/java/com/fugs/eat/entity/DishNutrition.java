package com.fugs.eat.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品营养（按标准一份）。
 * 一菜一条，由 uk_dish 保证；source/confidence/status 用于数据来源分级与复核。
 */
@Data
public class DishNutrition {

    private Long id;
    private Long dishId;
    private Integer servingG;
    private Integer caloriesKcal;
    private BigDecimal proteinG;
    private BigDecimal fatG;
    private BigDecimal carbsG;
    private BigDecimal fiberG;
    private Integer sodiumMg;
    private Integer source;
    private Integer confidence;
    private Integer status;
    private Long submittedBy;
    private Long reviewedBy;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
