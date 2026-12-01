package com.fugs.eat.vo;

import java.io.Serializable;

/**
 * 评价回复展示 VO。
 */
public class ReviewReplyVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long reviewId;
    private String nickname;
    private String content;
    private String createTime;
    private String dishName;
    private Integer auditStatus;
    private Integer riskScore;
    private Integer moderationSource;
    private String moderationSourceDesc;
    private String moderationReason;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getReviewId() {
        return reviewId;
    }

    public void setReviewId(Long reviewId) {
        this.reviewId = reviewId;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
    }

    public String getDishName() {
        return dishName;
    }

    public void setDishName(String dishName) {
        this.dishName = dishName;
    }

    public Integer getAuditStatus() {
        return auditStatus;
    }

    public void setAuditStatus(Integer auditStatus) {
        this.auditStatus = auditStatus;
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
}
