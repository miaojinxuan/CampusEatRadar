package com.fugs.eat.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 菜品。分数字段归 M4 ScoreService 写，M2 只读取展示。
 */
public class Dish {

    private Long id;
    private Long stallId;
    private String name;
    private BigDecimal price;
    private Integer mealType;
    private Integer meatType;
    private Integer spicyLevel;
    private Integer kcalMin;
    private Integer kcalMax;
    private String tags;
    private String allergen;
    private String imageUrl;
    private String description;
    private Integer scoreSum;
    private Integer scoreCnt;
    private BigDecimal avgScore;
    private BigDecimal bayesScore;
    private LocalDateTime scoreTime;
    private Integer status;
    private Integer pickCnt;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;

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

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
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

    public Integer getScoreSum() {
        return scoreSum;
    }

    public void setScoreSum(Integer scoreSum) {
        this.scoreSum = scoreSum;
    }

    public Integer getScoreCnt() {
        return scoreCnt;
    }

    public void setScoreCnt(Integer scoreCnt) {
        this.scoreCnt = scoreCnt;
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

    public LocalDateTime getScoreTime() {
        return scoreTime;
    }

    public void setScoreTime(LocalDateTime scoreTime) {
        this.scoreTime = scoreTime;
    }

    public Integer getStatus() {
        return status;
    }

    public void setStatus(Integer status) {
        this.status = status;
    }

    public Integer getPickCnt() {
        return pickCnt;
    }

    public void setPickCnt(Integer pickCnt) {
        this.pickCnt = pickCnt;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    public LocalDateTime getUpdateTime() {
        return updateTime;
    }

    public void setUpdateTime(LocalDateTime updateTime) {
        this.updateTime = updateTime;
    }

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }
}
