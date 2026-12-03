package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 干饭日历中的一天：heat 0~3 对应无记录 / 记餐 / 记餐+评价 / 三类都有。
 */
@Data
public class CalendarDayVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** yyyy-MM-dd */
    private String date;
    private int dayOfMonth;
    private int heat;
    private int mealCnt;
    private int reviewCnt;
    private int pickCnt;
}
