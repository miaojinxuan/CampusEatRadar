package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 许愿瓶标签行，用于统计减脂、夜宵、早餐等需求趋势。
 */
@Data
public class WishTagRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long bottleId;
    private String name;
}
