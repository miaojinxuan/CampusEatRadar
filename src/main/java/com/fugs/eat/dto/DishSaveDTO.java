package com.fugs.eat.dto;

import java.math.BigDecimal;

/**
 * 菜品新增 / 编辑表单。
 */
public class DishSaveDTO {

    private Long id;
    private Long stallId;
    private String name;
    private BigDecimal price;
    private Integer mealType;
    private Integer meatType;
    private Integer spicyLevel;
    private Integer kcalMin;
    private Integer kcalMax;
    private String allergen;
    private String imageUrl;
    private String description;
    private Integer status;
    /** 菜品角色标签 id（scope=6，单选）。 */
    private Long roleTagId;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getStallId() {
        return stallId;
    }

    public void setStallId(Long stallId) {
        this.stallId = stallId;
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

    public Integer getMeatType() {
        return meatType;
    }

    public void setMeatType(Integer meatType) {
        this.meatType = meatType;
    }

    public Integer getSpicyLevel() {
        return spicyLevel;
    }

    public void setSpicyLevel(Integer spicyLevel) {
        this.spicyLevel = spicyLevel;
    }

    public Integer getKcalMin() {
        return kcalMin;
    }

    public void setKcalMin(Integer kcalMin) {
        this.kcalMin = kcalMin;
    }

    public Integer getKcalMax() {
        return kcalMax;
    }

    public void setKcalMax(Integer kcalMax) {
        this.kcalMax = kcalMax;
    }

    public String getAllergen() {
        return allergen;
    }

    public void setAllergen(String allergen) {
        this.allergen = allergen;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Long getRoleTagId() {
        return roleTagId;
    }

    public void setRoleTagId(Long roleTagId) {
        this.roleTagId = roleTagId;
    }
}