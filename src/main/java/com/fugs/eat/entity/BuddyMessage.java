package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 搭子站内信：仅发起人与已通过成员可读写，不存任何外部联系方式。
 */
@Data
public class BuddyMessage {

    private Long id;
    private Long postId;
    private Long fromUserId;
    private Long toUserId;
    private String content;
    private LocalDateTime readTime;
    private LocalDateTime createTime;
}
