package com.fugs.eat.vo;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 摇一摇结果 / 今日食签条目。
 */
public class PickResultVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long pickId;
    private String reqId;
    private Long dishId;
    private String name;
    private BigDecimal price;
    private String imageUrl;
    private String canteenName;
    private String stallName;
    private Integer floorNo;
    private BigDecimal bayesScore;
    private Integer scoreCnt;
    private Integer mealType;
    private String mealTypeDesc;
    private String reason;
    private String pickDate;
    private String createTime;
    private Integer eaten;
    private Integer feedback;
    /** 一餐组合里除 anchor 之外的搭配菜 id，逗号分隔。 */
    private String comboIds;
    /** 今日食签展示用：整组菜名，如 香菇滑鸡饭 + 剁椒鱼头 + 柠檬茶。 */
    private String comboText;
    /** 当前结果的整组菜品，anchor 在第一位。 */
    private List<PickResultVO> combo;
    /** 菜品角色：主食 / 主菜 / 配菜 / 饮品。 */
    private String roleName;
    /** 整组合计价格。 */
    private BigDecimal totalPrice;

    public Long getPickId() {
        return pickId;
    }

    public void setPickId(Long pickId) {
        this.pickId = pickId;
    }

    public String getReqId() {
        return reqId;
    }

    public void setReqId(String reqId) {
        this.reqId = reqId;
    }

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

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getCanteenName() {
        return canteenName;
    }

    public void setCanteenName(String canteenName) {
        this.canteenName = canteenName;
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

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getPickDate() {
        return pickDate;
    }

    public void setPickDate(String pickDate) {
        this.pickDate = pickDate;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Integer getEaten() {
        return eaten;
    }

    public void setEaten(Integer eaten) {
        this.eaten = eaten;
    }

    public Integer getFeedback() {
        return feedback;
    }

    public void setFeedback(Integer feedback) {
        this.feedback = feedback;
    }

    public String getComboIds() {
        return comboIds;
    }

    public void setComboIds(String comboIds) {
        this.comboIds = comboIds;
    }

    public String getComboText() {
        return comboText;
    }

    public void setComboText(String comboText) {
        this.comboText = comboText;
    }

    public List<PickResultVO> getCombo() {
        return combo;
    }

    public void setCombo(List<PickResultVO> combo) {
        this.combo = combo;
    }

    public String getRoleName() {
        return roleName;
    }

    public void setRoleName(String roleName) {
        this.roleName = roleName;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }
}
