package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 宝藏图片，最多 3 张。
 */
@Data
public class FoodSpotImage {

    private Long id;
    private Long spotId;
    private String url;
    private Integer sort;
    private LocalDateTime createTime;
}
