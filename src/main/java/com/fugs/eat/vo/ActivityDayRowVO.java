package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 干饭日历按日聚合行：source 区分记餐 / 摇中吃过 / 评价。
 */
@Data
public class ActivityDayRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** yyyy-MM-dd */
    private String date;
    private String source;
    private Integer cnt;
}
