package com.fugs.eat.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 标签与业务对象的多态关联。target_type：1 菜品 / 2 评价 / 3 宝藏 / 4 搭子。
 */
@Data
public class TagRel {

    private Long id;
    private Long tagId;
    private Integer targetType;
    private Long targetId;
    private LocalDateTime createTime;
}
