package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 三张卡中的一张：类型 + 菜品 + 推荐理由。
 */
@Data
public class ThreeCardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** steady / fresh / light */
    private String type;
    private String typeName;
    private Long dishId;
    private String name;
    private BigDecimal price;
    private String imageUrl;
    private String canteenName;
    private String stallName;
    private Integer floorNo;
    private BigDecimal bayesScore;
    private Integer kcal;
    private BigDecimal protein;
    private String reason;
}
