package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 干饭漂流瓶。匿名只对前台展示生效，库内始终保留 user_id 便于审核追责。
 */
@Data
public class DriftBottle {

    private Long id;
    private Long userId;
    private Integer type;
    private String content;
    private Long dishId;
    private Long stallId;
    private Long canteenId;
    private Integer status;
    private Integer replyCnt;
    private Integer reportCnt;
    private String auditReason;
    private Integer riskScore;
    private Integer moderationSource;
    private LocalDateTime moderatedAt;
    private LocalDateTime expireTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
