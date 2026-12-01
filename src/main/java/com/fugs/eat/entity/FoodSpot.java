package com.fugs.eat.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 校外宝藏美食投稿。
 * 独立于 canteen/stall/dish，避免校外店污染菜品榜单与摇一摇。
 */
@Data
public class FoodSpot {

    private Long id;
    private String name;
    private Integer category;
    private Integer areaType;
    private String address;
    private String landmark;
    private BigDecimal lat;
    private BigDecimal lng;
    private BigDecimal priceAvg;
    private String openTime;
    private String coverUrl;
    private String reason;
    private Long submitterId;
    private Integer status;
    private String rejectReason;
    private Long mergedSpotId;
    private Integer wantCnt;
    private Integer beenCnt;
    private String dedupHash;
    private Long handlerId;
    private LocalDateTime handleTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
}
