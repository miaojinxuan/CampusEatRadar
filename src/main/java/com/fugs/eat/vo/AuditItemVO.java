package com.fugs.eat.vo;

import java.io.Serializable;

/**
 * 后台审核队列条目。只保留审核需要的信息，避免把用户隐私带进列表。
 */
public class AuditItemVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long dishId;
    private String dishName;
    private String stallName;
    private String canteenName;

    private String nickname;
    private Integer scoreOverall;
    private String content;
    private String imageUrls;
    private String tags;
    private String createTime;

    private Integer auditStatus;
    private String auditStatusDesc;
    private String rejectReason;
    private Integer riskScore;
    private Integer moderationSource;
    private String moderationSourceDesc;
    private String moderationReason;

    /** M16 评价可信度：分数 0~100、等级与展示文案。 */
    private Integer trustScore;
    private String trustLevel;
    private String trustLabel;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public String getDishName() {
        return dishName;
    }

    public void setDishName(String dishName) {
        this.dishName = dishName;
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

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public Integer getScoreOverall() {
        return scoreOverall;
    }

    public void setScoreOverall(Integer scoreOverall) {
        this.scoreOverall = scoreOverall;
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

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getAuditStatusDesc() {
        return auditStatusDesc;
    }

    public void setAuditStatusDesc(String auditStatusDesc) {
        this.auditStatusDesc = auditStatusDesc;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public Integer getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(Integer riskScore) {
        this.riskScore = riskScore;
    }

    public Integer getModerationSource() {
        return moderationSource;
    }

    public void setModerationSource(Integer moderationSource) {
        this.moderationSource = moderationSource;
    }

    public String getModerationSourceDesc() {
        return moderationSourceDesc;
    }

    public void setModerationSourceDesc(String moderationSourceDesc) {
        this.moderationSourceDesc = moderationSourceDesc;
    }

    public String getModerationReason() {
        return moderationReason;
    }

    public void setModerationReason(String moderationReason) {
        this.moderationReason = moderationReason;
    }

    public Integer getTrustScore() {
        return trustScore;
    }

    public void setTrustScore(Integer trustScore) {
        this.trustScore = trustScore;
    }

    public String getTrustLevel() {
        return trustLevel;
    }

    public void setTrustLevel(String trustLevel) {
        this.trustLevel = trustLevel;
    }

    public String getTrustLabel() {
        return trustLabel;
    }

    public void setTrustLabel(String trustLabel) {
        this.trustLabel = trustLabel;
    }
}
