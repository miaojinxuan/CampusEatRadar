package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 单日汇总：今日页与周趋势共用。
 */
@Data
public class DayStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    /** yyyy-MM-dd */
    private String date;
    /** MM-dd，图表横轴用。 */
    private String label;
    private Integer calories;
    private BigDecimal protein;
    private BigDecimal fat;
    private BigDecimal carbs;
    private Integer targetCalories;
}
