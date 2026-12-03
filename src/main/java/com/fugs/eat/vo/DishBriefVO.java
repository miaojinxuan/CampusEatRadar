package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 菜品精简信息：食潮与组合榜共用的只读投影。
 */
@Data
public class DishBriefVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    private String name;
    private BigDecimal price;
    private String imageUrl;
    private String stallName;
    /** 一份热量（千卡），无营养数据时为空。 */
    private Integer kcal;
}
