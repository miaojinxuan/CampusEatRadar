package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 一餐组合榜条目：组合键相同的摇中记录聚合后展示。
 */
@Data
public class ComboRankVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** 排序去重后的菜品 id 串，如 3-26-40。 */
    private String comboKey;
    private String comboText;
    private List<ComboItemVO> items;
    private BigDecimal totalPrice;
    private Integer totalKcal;
    private int count;
    private Long anchorDishId;
}
