package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 今日页「常吃 / 最近」快捷项：来自本人的历史记餐，附菜品图与默认份数。
 */
@Data
public class QuickMealVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    private String name;
    private String imageUrl;
    private Integer times;
    private BigDecimal defaultServings;
    private String lastDate;
}
