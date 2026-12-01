package com.fugs.eat.vo;

import java.io.Serializable;

/**
 * 近 7 天被摇中次数 Top N，热度榜口径。
 */
public class PickTopVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    private String name;
    private String stallName;
    private String canteenName;
    private Integer pickCnt;
    private Integer userCnt;
    private Integer eatenCnt;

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

    public String getStallName() {
        return stallName;
    }

    public void setStallName(String stallName) {
        this.stallName = stallName;
    }

    public String getCanteenName() {
        return canteenName;
    }

    public void setCanteenName(String canteenName) {
        this.canteenName = canteenName;
    }

    public Integer getPickCnt() {
        return pickCnt;
    }

    public void setPickCnt(Integer pickCnt) {
        this.pickCnt = pickCnt;
    }

    public Integer getUserCnt() {
        return userCnt;
    }

    public void setUserCnt(Integer userCnt) {
        this.userCnt = userCnt;
    }

    public Integer getEatenCnt() {
        return eatenCnt;
    }

    public void setEatenCnt(Integer eatenCnt) {
        this.eatenCnt = eatenCnt;
    }
}
