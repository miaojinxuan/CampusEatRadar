package com.fugs.eat.dto;

import lombok.Data;

/**
 * 用户申请新标签入参，提交后进入待审状态。
 */
@Data
public class TagApplyDTO {

    private String name;
    private Integer scope;
}
