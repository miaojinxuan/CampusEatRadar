package com.fugs.eat.entity;

import java.time.LocalDateTime;

/**
 * 评价。审核通过前不计入 dish 分数，分数只由 M4 ScoreService 重算。
 */
public class Review {

    private Long id;
    private Long dishId;
    private Long stallId;
    private Long userId;

    private Integer scoreOverall;
    private Integer scoreTaste;
    private Integer scorePortion;
    private Integer scoreValue;
    private Integer scoreHygiene;

    private String content;
    private String imageUrls;
    private String tags;
    private Integer isAnon;

    private Integer auditStatus;
    private String rejectReason;
    private Integer visibleStatus;
    private Integer riskScore;
    private Integer moderationSource;
    private LocalDateTime moderatedAt;
    private Long appendTo;

    private Integer usefulCnt;
    private Integer reportCnt;
    private Integer likeCnt;
    private Integer replyCnt;

    private String ipHash;
    private String deviceHash;

    private LocalDateTime createTime;
    private LocalDateTime updateTime;
    private Integer deleted;
    private LocalDateTime deletedTime;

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

    public Long getStallId() {
        return stallId;
    }

    public void setStallId(Long stallId) {
        this.stallId = stallId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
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

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
    }

    public String getRejectReason() {
        return rejectReason;
    }

    public void setRejectReason(String rejectReason) {
        this.rejectReason = rejectReason;
    }

    public Integer getVisibleStatus() {
        return visibleStatus;
    }

    public void setVisibleStatus(Integer visibleStatus) {
        this.visibleStatus = visibleStatus;
    }

    public Long getAppendTo() {
        return appendTo;
    }

    public void setAppendTo(Long appendTo) {
        this.appendTo = appendTo;
    }

    public Integer getUsefulCnt() {
        return usefulCnt;
    }

    public void setUsefulCnt(Integer usefulCnt) {
        this.usefulCnt = usefulCnt;
    }

    public Integer getReportCnt() {
        return reportCnt;
    }

    public void setReportCnt(Integer reportCnt) {
        this.reportCnt = reportCnt;
    }

    public Integer getLikeCnt() {
        return likeCnt;
    }

    public void setLikeCnt(Integer likeCnt) {
        this.likeCnt = likeCnt;
    }

    public Integer getReplyCnt() {
        return replyCnt;
    }

    public void setReplyCnt(Integer replyCnt) {
        this.replyCnt = replyCnt;
    }

    public String getIpHash() {
        return ipHash;
    }

    public void setIpHash(String ipHash) {
        this.ipHash = ipHash;
    }

    public String getDeviceHash() {
        return deviceHash;
    }

    public void setDeviceHash(String deviceHash) {
        this.deviceHash = deviceHash;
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

    public LocalDateTime getDeletedTime() {
        return deletedTime;
    }

    public void setDeletedTime(LocalDateTime deletedTime) {
        this.deletedTime = deletedTime;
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

    public LocalDateTime getModeratedAt() {
        return moderatedAt;
    }

    public void setModeratedAt(LocalDateTime moderatedAt) {
        this.moderatedAt = moderatedAt;
    }
}
