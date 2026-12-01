package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 7 天趋势：以结束日期向前 7 天，缺失日期补 0。
 */
@Data
public class WeekNutritionVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String startDate;
    private String endDate;
    private Integer targetCalories;
    private Integer averageCalories;
    private BigDecimal averageProtein;
    private List<DayStatVO> days;
}
