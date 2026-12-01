package com.fugs.eat.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 近 14 天评价趋势的一天。
 */
public class TrendVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String date;
    private Integer reviewCnt;
    private BigDecimal avgScore;

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public Integer getReviewCnt() {
        return reviewCnt;
    }

    public void setReviewCnt(Integer reviewCnt) {
        this.reviewCnt = reviewCnt;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }
}
