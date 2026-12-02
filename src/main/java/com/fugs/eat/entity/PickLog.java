package com.fugs.eat.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 一次摇中记录，同时承载今日食签、吃过确认与反馈。
 */
public class PickLog {

    private Long id;
    private Long userId;
    private Long dishId;
    private LocalDate pickDate;
    private Integer mealType;
    private Integer method;
    private Integer eaten;
    private LocalDateTime eatenTime;
    private Integer feedback;
    private String reqId;
    /** 一餐组合的搭配菜 id，逗号分隔；anchor 仍在 dishId。 */
    private String comboIds;
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public LocalDate getPickDate() {
        return pickDate;
    }

    public void setPickDate(LocalDate pickDate) {
        this.pickDate = pickDate;
    }

    public Integer getMealType() {
        return mealType;
    }

    public void setMealType(Integer mealType) {
        this.mealType = mealType;
    }

    public Integer getMethod() {
        return method;
    }

    public void setMethod(Integer method) {
        this.method = method;
    }

    public Integer getEaten() {
        return eaten;
    }

    public void setEaten(Integer eaten) {
        this.eaten = eaten;
    }

    public LocalDateTime getEatenTime() {
        return eatenTime;
    }

    public void setEatenTime(LocalDateTime eatenTime) {
        this.eatenTime = eatenTime;
    }

    public Integer getFeedback() {
        return feedback;
    }

    public void setFeedback(Integer feedback) {
        this.feedback = feedback;
    }

    public String getReqId() {
        return reqId;
    }

    public void setReqId(String reqId) {
        this.reqId = reqId;
    }

    public String getComboIds() {
        return comboIds;
    }

    public void setComboIds(String comboIds) {
        this.comboIds = comboIds;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
