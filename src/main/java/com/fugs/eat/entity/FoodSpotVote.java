package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 宝藏投票：1 想去 / 2 吃过，一个用户对一个宝藏只有一条。
 */
@Data
public class FoodSpotVote {

    private Long id;
    private Long spotId;
    private Long userId;
    private Integer voteType;
    private LocalDateTime createTime;
}
