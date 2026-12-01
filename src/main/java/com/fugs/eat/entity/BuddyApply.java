package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 搭子加入申请。status：0 待审 / 1 通过 / 2 拒绝 / 3 取消；一人一帖一条。
 */
@Data
public class BuddyApply {

    private Long id;
    private Long postId;
    private Long userId;
    private String message;
    private Integer status;
    private LocalDateTime handleTime;
    private LocalDateTime createTime;
}
