package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 许愿榜计数项：菜品 / 档口 / 食堂 / 标签共用。
 */
@Data
public class WishCountVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private int count;
    /** 附加说明，例如菜品所属食堂与档口。 */
    private String extra;
}
