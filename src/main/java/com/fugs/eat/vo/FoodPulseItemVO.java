package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 校园食潮卡片：首页“此刻食堂”横向卡片组。
 */
@Data
public class FoodPulseItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    private String name;
    private String stallName;
    private BigDecimal price;
    private String imageUrl;
    /** 加权衰减后的原始热度，仅用于调试。 */
    private double heat;
    /** 归一化热度分 1~100，前端画热度条。 */
    private int score;
}
