package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 组合中的单道菜。
 */
@Data
public class ComboItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    private String name;
    private BigDecimal price;
    private Integer kcal;
}
