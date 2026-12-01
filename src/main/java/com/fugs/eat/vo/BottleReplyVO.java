package com.fugs.eat.vo;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 漂流瓶回应出参。
 */
@Data
public class BottleReplyVO {

    private Long id;
    private Long bottleId;
    private Long userId;
    private String content;
    private Long dishId;
    private String dishName;
    private Integer status;
    private String statusDesc;
    private Integer riskScore;
    private Integer moderationSource;
    private String moderationSourceDesc;
    private String moderationReason;
    private String authorLabel;
    private boolean mine;
    @JsonIgnore
    private LocalDateTime createTime;
    private String ageDesc;
}
