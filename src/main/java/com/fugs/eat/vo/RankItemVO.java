package com.fugs.eat.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 榜单条目：三榜共用，rankScore 为当前榜的排序指标。
 */
public class RankItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer rankNo;
    private Long dishId;
    private String name;
    private BigDecimal price;
    private BigDecimal avgScore;
    private BigDecimal bayesScore;
    private Integer scoreCnt;
    private Integer pickCnt;
    private String imageUrl;
    private String stallName;
    private Integer floorNo;
    private String canteenName;
    private BigDecimal rankScore;

    public Integer getRankNo() {
        return rankNo;
    }

    public void setRankNo(Integer rankNo) {
        this.rankNo = rankNo;
    }

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }

    public BigDecimal getBayesScore() {
        return bayesScore;
    }

    public void setBayesScore(BigDecimal bayesScore) {
        this.bayesScore = bayesScore;
    }

    public Integer getScoreCnt() {
        return scoreCnt;
    }

    public void setScoreCnt(Integer scoreCnt) {
        this.scoreCnt = scoreCnt;
    }

    public Integer getPickCnt() {
        return pickCnt;
    }

    public void setPickCnt(Integer pickCnt) {
        this.pickCnt = pickCnt;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getStallName() {
        return stallName;
    }

    public void setStallName(String stallName) {
        this.stallName = stallName;
    }

    public Integer getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Integer floorNo) {
        this.floorNo = floorNo;
    }

    public String getCanteenName() {
        return canteenName;
    }

    public void setCanteenName(String canteenName) {
        this.canteenName = canteenName;
    }

    public BigDecimal getRankScore() {
        return rankScore;
    }

    public void setRankScore(BigDecimal rankScore) {
        this.rankScore = rankScore;
    }
}
