package com.fugs.eat.dto;

import java.math.BigDecimal;

/**
 * 菜品查询条件：前台筛选与后台列表共用。
 */
public class DishQueryDTO {

    private int pageNum = 1;
    private int pageSize = 12;

    private Integer canteenId;
    private Long stallId;
    /** 按标签过滤，走 tag_rel(target_type=1)。 */
    private Long tagId;
    private Integer mealType;
    private Integer meatType;
    /** 价格上限，<= 该值 */
    private BigDecimal maxPrice;
    /** 只看不辣 */
    private Boolean noSpicy;
    private String keyword;
    /** 排序白名单：score / priceAsc / priceDesc / new */
    private String sort;

    /** 后台筛选状态；前台由 Controller 强制 visibleOnly */
    private Integer status;
    /** true：隐藏下架菜品，但保留售罄 */
    private boolean visibleOnly;

    public int getPageNum() {
        return pageNum;
    }

    public void setPageNum(int pageNum) {
        this.pageNum = pageNum;
    }

    public int getPageSize() {
        return pageSize;
    }

    public void setPageSize(int pageSize) {
        this.pageSize = pageSize;
    }

    public Integer getCanteenId() {
        return canteenId;
    }

    public void setCanteenId(Integer canteenId) {
        this.canteenId = canteenId;
    }

    public Long getStallId() {
        return stallId;
    }

    public void setStallId(Long stallId) {
        this.stallId = stallId;
    }

    public Long getTagId() {
        return tagId;
    }

    public void setTagId(Long tagId) {
        this.tagId = tagId;
    }

    public Integer getMealType() {
        return mealType;
    }

    public void setMealType(Integer mealType) {
        this.mealType = mealType;
    }

    public Integer getMeatType() {
        return meatType;
    }

    public void setMeatType(Integer meatType) {
        this.meatType = meatType;
    }

    public BigDecimal getMaxPrice() {
        return maxPrice;
    }

    public void setMaxPrice(BigDecimal maxPrice) {
        this.maxPrice = maxPrice;
    }

    public Boolean getNoSpicy() {
        return noSpicy;
    }

    public void setNoSpicy(Boolean noSpicy) {
        this.noSpicy = noSpicy;
    }

    public String getKeyword() {
        return keyword;
    }

    public void setKeyword(String keyword) {
        this.keyword = keyword;
    }

    public String getSort() {
        return sort;
    }

    public void setSort(String sort) {
        this.sort = sort;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public boolean isVisibleOnly() {
        return visibleOnly;
    }

    public void setVisibleOnly(boolean visibleOnly) {
        this.visibleOnly = visibleOnly;
    }
}
