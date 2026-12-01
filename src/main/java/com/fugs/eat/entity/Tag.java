package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 标签字典。scope：1 兴趣 / 2 口味 / 3 场景 / 4 通用；
 * status：0 待审 / 1 启用 / 2 禁用。同 scope 下 normalized_name 唯一。
 */
@Data
public class Tag {

    private Long id;
    private String name;
    private String normalizedName;
    private Integer scope;
    private Integer status;
    private Integer useCount;
    private Integer hotScore;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
