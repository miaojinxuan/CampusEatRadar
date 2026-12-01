package com.fugs.eat.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 宝藏投稿表单。
 */
@Data
public class SpotSubmitDTO {

    private String name;
    private Integer category;
    private Integer areaType;
    private String address;
    private String landmark;
    private BigDecimal priceAvg;
    private String openTime;
    private String reason;
    /** 逗号分隔的 /upload/... 地址，最多 3 张 */
    private String imageUrls;
}
