package com.fugs.eat.dto;

import lombok.Data;

import java.util.List;

/**
 * 投瓶入参。type 只允许 1~3，content ≤80 字，标签最多 3 个。
 */
@Data
public class BottleSaveDTO {

    private Integer type;
    private String content;
    private Long dishId;
    private List<Long> tagIds;
}
