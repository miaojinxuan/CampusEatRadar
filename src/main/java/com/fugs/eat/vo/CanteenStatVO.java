package com.fugs.eat.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 各食堂均分：按有效评价加权，只统计在售菜品。
 */
public class CanteenStatVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer canteenId;
    private String canteenName;
    private BigDecimal avgScore;
    private Integer dishCnt;
    private Integer reviewCnt;

    public Integer getCanteenId() {
        return canteenId;
    }

    public void setCanteenId(Integer canteenId) {
        this.canteenId = canteenId;
    }

    public String getCanteenName() {
        return canteenName;
    }

    public void setCanteenName(String canteenName) {
        this.canteenName = canteenName;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }

    public Integer getDishCnt() {
        return dishCnt;
    }

    public void setDishCnt(Integer dishCnt) {
        this.dishCnt = dishCnt;
    }

    public Integer getReviewCnt() {
        return reviewCnt;
    }

    public void setReviewCnt(Integer reviewCnt) {
        this.reviewCnt = reviewCnt;
    }
}
