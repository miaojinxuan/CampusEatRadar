package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 干饭 Wrapped 最常吃菜品。
 */
@Data
public class WrappedTopDishVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    private String name;
    private Integer count;
    private BigDecimal price;
}
