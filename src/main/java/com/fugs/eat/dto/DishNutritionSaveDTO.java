package com.fugs.eat.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 后台单菜营养保存表单。
 */
@Data
public class DishNutritionSaveDTO {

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
}
