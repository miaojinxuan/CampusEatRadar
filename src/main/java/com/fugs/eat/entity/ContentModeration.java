package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 内容自动审核记录，对应 content_moderation。
 */
@Data
public class ContentModeration {

    private Long id;
    private Integer targetType;
    private Long targetId;
    private Long userId;
    private String contentHash;
    private Integer riskScore;
    private Integer decision;
    private Integer source;
    private String ruleHits;
    private String reason;
    private String engineVersion;
    private Long reviewerId;
    private Integer reviewAction;
    private String reviewReason;
    private LocalDateTime createdAt;
    private LocalDateTime reviewedAt;
    private LocalDateTime updateTime;
}
