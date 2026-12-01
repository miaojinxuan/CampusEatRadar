package com.fugs.eat.vo;

/**
 * 菜品详情：卡片字段 + 描述/热量/过敏原/时间。
 */
public class DishDetailVO extends DishCardVO {

    private static final long serialVersionUID = 1L;

    private Long stallId;
    private String description;
    private Integer kcalMin;
    private Integer kcalMax;
    private String allergen;
    private String category;
    private String createTime;

    public Long getStallId() {
        return stallId;
    }

    public void setStallId(Long stallId) {
        this.stallId = stallId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }
}
