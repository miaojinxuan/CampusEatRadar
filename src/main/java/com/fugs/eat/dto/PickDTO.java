package com.fugs.eat.dto;

import java.math.BigDecimal;

/**
 * 摇一摇入参：约束条件 + 前端请求号（幂等）。
 */
public class PickDTO {

    private Integer mealType;
    private Long canteenId;
    private BigDecimal maxPrice;
    private Integer meatType;
    private Boolean noSpicy;
    private String reqId;
    /** 1 摇一摇 2 转盘 3 条件筛选后随机 */
    private Integer method;

    public Integer getMealType() {
        return mealType;
    }

    public void setMealType(Integer mealType) {
        this.mealType = mealType;
    }

    public Long getCanteenId() {
        return canteenId;
    }

    public void setCanteenId(Long canteenId) {
        this.canteenId = canteenId;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Integer getMeatType() {
        return meatType;
    }

    public void setMeatType(Integer meatType) {
        this.meatType = meatType;
    }

    public Boolean getNoSpicy() {
        return noSpicy;
    }

    public void setNoSpicy(Boolean noSpicy) {
        this.noSpicy = noSpicy;
    }

    public String getReqId() {
        return reqId;
    }

    public void setReqId(String reqId) {
        this.reqId = reqId;
    }

    public Integer getMethod() {
        return method;
    }

    public void setMethod(Integer method) {
        this.method = method;
    }
}
