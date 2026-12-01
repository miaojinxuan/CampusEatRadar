package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户捞瓶记录：uk(bottle_id,user_id) 保证同一瓶永远不会重复分发给同一人。
 */
@Data
public class DriftBottlePick {

    private Long id;
    private Long bottleId;
    private Long userId;
    private LocalDate pickDate;
    /** 0未回应 1已回应 2已举报 */
    private Integer acted;
    private LocalDateTime createTime;
}
