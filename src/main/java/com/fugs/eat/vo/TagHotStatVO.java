package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 近 7 天标签使用量，用于重算热门分。
 */
@Data
public class TagHotStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long tagId;
    private Integer cnt;
}
