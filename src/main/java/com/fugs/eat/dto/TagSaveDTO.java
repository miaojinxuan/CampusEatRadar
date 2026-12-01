package com.fugs.eat.dto;

import lombok.Data;

/**
 * 后台标签保存入参：id 为空新增，否则改名/改 scope/改状态。
 */
@Data
public class TagSaveDTO {

    private Long id;
    private String name;
    private Integer scope;
    private Integer status;
}
