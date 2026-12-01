package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 一条记餐记录（营养为写入时快照）。
 */
@Data
public class MealLogVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Integer mealType;
    private String mealTypeDesc;
    private Long dishId;
    private String nameSnapshot;
    private BigDecimal servings;
    private Integer caloriesKcal;
    private BigDecimal proteinG;
    private BigDecimal fatG;
    private BigDecimal carbsG;
    private String createTime;
}
