package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 菜品营养展示对象：详情营养卡、今日快捷与后台列表共用。
 * dishId 为主键关联，nutritionId 为空表示尚未录入。
 */
@Data
public class NutritionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long nutritionId;
    private Long dishId;
    private String dishName;
    private String canteenName;
    private String stallName;
    private BigDecimal price;
    private Integer servingG;
    private Integer caloriesKcal;
    private BigDecimal proteinG;
    private BigDecimal fatG;
    private BigDecimal carbsG;
    private BigDecimal fiberG;
    private Integer sodiumMg;
    private Integer source;
    private String sourceDesc;
    private Integer confidence;
    private String confidenceDesc;
    private Integer status;
    private String statusDesc;
    private String updateTime;

    /** 是否已录入营养；null 的 nutritionId 视为缺失，前端不得按 0 千卡展示。 */
    public boolean isCovered() {
        return nutritionId != null;
    }
}
