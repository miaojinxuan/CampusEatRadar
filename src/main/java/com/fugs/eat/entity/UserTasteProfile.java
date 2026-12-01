package com.fugs.eat.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 用户干饭画像快照，一人一条。
 * 只存聚合结果，明细永远从 review/favorite/meal_log/pick_log/buddy_* 现算；
 * JSON 列以字符串读写，由 Service 负责序列化与解析。
 */
@Data
public class UserTasteProfile {

    private Long userId;
    private Integer dataCount;
    private Integer confidence;
    private String personaCode;
    private String personaName;
    private Long personaTagId;
    private BigDecimal spicyAvg;
    private BigDecimal priceAvg;
    private Integer kcalAvg;
    private Integer healthScore;
    private BigDecimal meatRatio;
    private BigDecimal nightRatio;
    private BigDecimal novelty;
    private String radar;
    private String topTags;
    private String canteenTop;
    private String mealTime;
    private Integer version;
    private Integer hidden;
    private LocalDateTime computedAt;
}
