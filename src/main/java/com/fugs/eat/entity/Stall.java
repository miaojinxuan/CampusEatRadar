package com.fugs.eat.entity;

import java.math.BigDecimal;

/**
 * 档口 / 窗口。
 */
public class Stall {

    private Long id;
    private Integer canteenId;
    private Integer floorNo;
    private String name;
    private String category;
    private Long managerId;
    private Integer status;
    private Integer dishCnt;
    private BigDecimal avgScore;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Integer getCanteenId() {
        return canteenId;
    }

    public void setCanteenId(Integer canteenId) {
        this.canteenId = canteenId;
    }

    public Integer getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Integer floorNo) {
        this.floorNo = floorNo;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getDishCnt() {
        return dishCnt;
    }

    public void setDishCnt(Integer dishCnt) {
        this.dishCnt = dishCnt;
    }

    public BigDecimal getAvgScore() {
        return avgScore;
    }

    public void setAvgScore(BigDecimal avgScore) {
        this.avgScore = avgScore;
    }
}
