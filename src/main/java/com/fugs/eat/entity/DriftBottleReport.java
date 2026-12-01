package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 漂流瓶举报，同一用户对同一对象只允许一次。
 */
@Data
public class DriftBottleReport {

    public static final int TARGET_BOTTLE = 1;
    public static final int TARGET_REPLY = 2;

    private Long id;
    private Integer targetType;
    private Long targetId;
    private Long userId;
    private String reason;
    private Integer handled;
    private LocalDateTime createTime;
}
