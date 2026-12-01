package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 漂流瓶回应：一瓶一人一条，先发后审。
 */
@Data
public class DriftBottleReply {

    private Long id;
    private Long bottleId;
    private Long userId;
    private String content;
    private Long dishId;
    private Integer status;
    private Integer reportCnt;
    private Integer riskScore;
    private Integer moderationSource;
    private LocalDateTime moderatedAt;
    private LocalDateTime createTime;
}
