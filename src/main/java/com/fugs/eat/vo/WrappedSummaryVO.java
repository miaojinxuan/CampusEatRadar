package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 干饭 Wrapped 汇总：一条查询返回区间内的核心计数与总量。
 */
@Data
public class WrappedSummaryVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer mealCnt;
    private Integer calories;
    private BigDecimal protein;
    private Integer dishKinds;
    private Integer lateNightCnt;
    private String latestMeal;
    private BigDecimal cost;
    private Integer reviewCnt;
    private BigDecimal reviewAvg;
    private Integer pickCnt;
    private Integer eatenCnt;
    private Integer favoriteCnt;
}
