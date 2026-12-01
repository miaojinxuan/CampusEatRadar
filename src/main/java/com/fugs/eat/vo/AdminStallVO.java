package com.fugs.eat.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 后台档口列表行：档口基础信息 + 食堂名、负责人昵称与菜品聚合。
 */
public class AdminStallVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Integer canteenId;
    private String canteenName;
    private Integer floorNo;
    private String name;
    private String category;
    private String description;
    private Long managerId;
    private String managerName;
    private Integer status;
    private Integer sort;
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

    public String getCanteenName() {
        return canteenName;
    }

    public void setCanteenName(String canteenName) {
        this.canteenName = canteenName;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getManagerId() {
        return managerId;
    }

    public void setManagerId(Long managerId) {
        this.managerId = managerId;
    }

    public String getManagerName() {
        return managerName;
    }

    public void setManagerName(String managerName) {
        this.managerName = managerName;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getSort() {
        return sort;
    }

    public void setSort(Integer sort) {
        this.sort = sort;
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
