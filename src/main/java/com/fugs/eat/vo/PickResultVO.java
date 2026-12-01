package com.fugs.eat.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 摇一摇结果 / 今日食签条目。
 */
public class PickResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long pickId;
    private String reqId;
    private Long dishId;
    private String name;
    private BigDecimal price;
    private String imageUrl;
    private String canteenName;
    private String stallName;
    private Integer floorNo;
    private BigDecimal bayesScore;
    private Integer scoreCnt;
    private Integer mealType;
    private String mealTypeDesc;
    private String reason;
    private String pickDate;
    private String createTime;
    private Integer eaten;
    private Integer feedback;

    public Long getPickId() {
        return pickId;
    }

    public void setPickId(Long pickId) {
        this.pickId = pickId;
    }

    public String getReqId() {
        return reqId;
    }

    public void setReqId(String reqId) {
        this.reqId = reqId;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCanteenName() {
        return canteenName;
    }

    public void setCanteenName(String canteenName) {
        this.canteenName = canteenName;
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

    public Integer getMealType() {
        return mealType;
    }

    public void setMealType(Integer mealType) {
        this.mealType = mealType;
    }

    public String getMealTypeDesc() {
        return mealTypeDesc;
    }

    public void setMealTypeDesc(String mealTypeDesc) {
        this.mealTypeDesc = mealTypeDesc;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPickDate() {
        return pickDate;
    }

    public void setPickDate(String pickDate) {
        this.pickDate = pickDate;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Integer getEaten() {
        return eaten;
    }

    public void setEaten(Integer eaten) {
        this.eaten = eaten;
    }

    public Integer getFeedback() {
        return feedback;
    }

    public void setFeedback(Integer feedback) {
        this.feedback = feedback;
    }
}
