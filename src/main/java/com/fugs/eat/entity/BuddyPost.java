package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 饭搭子招募帖。status：0 待审 / 1 招募中 / 2 已满 / 3 已结束 / 4 下线或驳回。
 */
@Data
public class BuddyPost {

    private Long id;
    private Long userId;
    /** 想一起吃的菜品，可空；为空表示只约地点不锁菜品。 */
    private Long dishId;
    private String title;
    private String content;
    private Integer activityType;
    private String location;
    private LocalDateTime startTime;
    private Integer maxMembers;
    private Integer joinedCount;
    private Integer status;
    private LocalDateTime expireTime;
    private String auditReason;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
