package com.fugs.eat.dto;

import lombok.Data;

/**
 * 回应入参。content ≤60 字，dishId 可为空，用于“顺带推荐一道菜”。
 */
@Data
public class BottleReplyDTO {

    private String content;
    private Long dishId;
}
