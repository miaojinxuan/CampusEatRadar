package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 用户-菜品名称投影，用于计算口味邻居的共同菜品。
 */
@Data
public class UserDishRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private Long dishId;
    private String name;
}
