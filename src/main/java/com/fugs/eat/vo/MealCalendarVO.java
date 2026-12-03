package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.List;

/**
 * 干饭日历月视图：本月天数、连续天数与逐日热度。
 */
@Data
public class MealCalendarVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** yyyy-MM */
    private String month;
    private int activeDays;
    private int mealCount;
    private int currentStreak;
    private int longestStreak;
    private List<CalendarDayVO> days;
}
