package com.fugs.eat.dto;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 画像聚合的原始行为事件（180 天窗口内）。
 * 由 UNION 查询拼出，同一用户一次查完，避免逐类 N 次查询。
 */
@Data
public class TasteEventDTO {

    /** review / favorite / meal / pick_eaten / pick / buddy / buddy_apply */
    private String eventType;
    private Long eventId;
    private Long dishId;
    private LocalDateTime eventTime;
    /** 基础权重：评价5 收藏4 记餐3 摇中并吃过3 饭搭子2 仅摇中1.5 */
    private BigDecimal baseWeight;
    private BigDecimal price;
    private Integer spicyLevel;
    private Integer meatType;
    private Integer kcal;
    private String canteenName;
    private String dishTags;
    private String reviewTags;
}
