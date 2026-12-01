package com.fugs.eat.dto;

/**
 * 评价提交入参。分项评分可为空，总评必填。
 */
public class ReviewSubmitDTO {

    private Long dishId;
    private Integer scoreOverall;
    private Integer scoreTaste;
    private Integer scorePortion;
    private Integer scoreValue;
    private Integer scoreHygiene;
    private String content;
    private String imageUrls;
    private String tags;
    private Integer isAnon;

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public Integer getScoreOverall() {
        return scoreOverall;
    }

    public void setScoreOverall(Integer scoreOverall) {
        this.scoreOverall = scoreOverall;
    }

    public Integer getScoreTaste() {
        return scoreTaste;
    }

    public void setScoreTaste(Integer scoreTaste) {
        this.scoreTaste = scoreTaste;
    }

    public Integer getScorePortion() {
        return scorePortion;
    }

    public void setScorePortion(Integer scorePortion) {
        this.scorePortion = scorePortion;
    }

    public Integer getScoreValue() {
        return scoreValue;
    }

    public void setScoreValue(Integer scoreValue) {
        this.scoreValue = scoreValue;
    }

    public Integer getScoreHygiene() {
        return scoreHygiene;
    }

    public void setScoreHygiene(Integer scoreHygiene) {
        this.scoreHygiene = scoreHygiene;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getImageUrls() {
        return imageUrls;
    }

    public void setImageUrls(String imageUrls) {
        this.imageUrls = imageUrls;
    }

    public String getTags() {
        return tags;
    }

    public void setTags(String tags) {
        this.tags = tags;
    }

    public Integer getIsAnon() {
        return isAnon;
    }

    public void setIsAnon(Integer isAnon) {
        this.isAnon = isAnon;
    }
}
