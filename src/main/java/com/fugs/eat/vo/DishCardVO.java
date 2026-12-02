package com.fugs.eat.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 菜品卡片：列表页用，带档口/食堂冗余名。
 */
public class DishCardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private BigDecimal price;
    private Integer mealType;
    private String mealTypeDesc;
    private Integer meatType;
    private String meatTypeDesc;
    private Integer spicyLevel;
    private String spicyDesc;
    private BigDecimal avgScore;
    private BigDecimal bayesScore;
    private Integer scoreCnt;
    private String imageUrl;
    private String tags;
    /** 菜品角色：主食 / 主菜 / 配菜 / 饮品。 */
    private String roleName;
    private String stallName;
    private String canteenName;
    private Integer floorNo;
    private Integer status;
    private String statusDesc;
    /** 当前登录用户是否已收藏；列表页直接渲染心形，未登录恒为 false。 */
    private boolean favorited;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public Integer getMeatType() {
        return meatType;
    }

    public void setMeatType(Integer meatType) {
        this.meatType = meatType;
    }

    public String getMeatTypeDesc() {
        return meatTypeDesc;
    }

    public void setMeatTypeDesc(String meatTypeDesc) {
        this.meatTypeDesc = meatTypeDesc;
    }

    public Integer getSpicyLevel() {
        return spicyLevel;
    }

    public void setSpicyLevel(Integer spicyLevel) {
        this.spicyLevel = spicyLevel;
    }

    public String getSpicyDesc() {
        return spicyDesc;
    }

    public void setSpicyDesc(String spicyDesc) {
        this.spicyDesc = spicyDesc;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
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

    public Integer getFloorNo() {
        return floorNo;
    }

    public void setFloorNo(Integer floorNo) {
        this.floorNo = floorNo;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public String getStatusDesc() {
        return statusDesc;
    }

    public void setStatusDesc(String statusDesc) {
        this.statusDesc = statusDesc;
    }

    public boolean isFavorited() {
        return favorited;
    }

    public void setFavorited(boolean favorited) {
        this.favorited = favorited;
    }
}
