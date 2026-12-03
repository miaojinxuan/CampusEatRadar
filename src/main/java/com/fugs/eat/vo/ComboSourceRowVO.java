package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 组合榜原始行：anchor 为 dishId，搭配菜在 comboIds 中以逗号分隔。
 */
@Data
public class ComboSourceRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    private String comboIds;
}
