package com.fugs.eat.vo;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 摇一摇候选菜品，只带抽样需要的字段。
 */
public class PickCandidateVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private BigDecimal price;
    private BigDecimal bayesScore;
    private Integer scoreCnt;
    private Integer pickCnt;
    private String imageUrl;
    private String stallName;
    private Integer floorNo;
    private String canteenName;
    private Long stallId;
    private String stallCategory;
    private Long canteenId;
    /** 菜品角色：主食 / 主菜 / 配菜 / 饮品；未设置时为空。 */
    private String dishRole;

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

    public Integer getPickCnt() {
        return pickCnt;
    }

    public void setPickCnt(Integer pickCnt) {
        this.pickCnt = pickCnt;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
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

    public String getCanteenName() {
        return canteenName;
    }

    public void setCanteenName(String canteenName) {
        this.canteenName = canteenName;
    }

    public Long getStallId() {
        return stallId;
    }

    public void setStallId(Long stallId) {
        this.stallId = stallId;
    }

    public String getStallCategory() {
        return stallCategory;
    }

    public void setStallCategory(String stallCategory) {
        this.stallCategory = stallCategory;
    }

    public Long getCanteenId() {
        return canteenId;
    }

    public void setCanteenId(Long canteenId) {
        this.canteenId = canteenId;
    }

    public String getDishRole() {
        return dishRole;
    }

    public void setDishRole(String dishRole) {
        this.dishRole = dishRole;
    }
}
