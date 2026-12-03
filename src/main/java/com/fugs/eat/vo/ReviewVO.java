package com.fugs.eat.vo;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 评价展示 VO：详情页评价列表与「我的评价」共用。
 */
public class ReviewVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long dishId;
    private String dishName;
    private Long stallId;
    private String stallName;
    private String canteenName;

    private String nickname;
    private Integer scoreOverall;
    private Integer scoreTaste;
    private Integer scorePortion;
    private Integer scoreValue;
    private Integer scoreHygiene;

    private String content;
    private String imageUrls;
    private String tags;

    private Integer auditStatus;
    private String auditStatusDesc;
    private String rejectReason;
    private Integer visibleStatus;

    private Integer usefulCnt;
    private Integer replyCnt;
    private String createTime;

    /** M16 评价可信度：分数 0~100、等级与展示文案。 */
    private Integer trustScore;
    private String trustLevel;
    private String trustLabel;

    private Integer deleted;
    private Boolean canRestore;

    private List<ReviewReplyVO> replies = new ArrayList<>();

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

    public Long getStallId() {
        return stallId;
    }

    public void setStallId(Long stallId) {
        this.stallId = stallId;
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

    public Integer getVisibleStatus() {
        return visibleStatus;
    }

    public void setVisibleStatus(Integer visibleStatus) {
        this.visibleStatus = visibleStatus;
    }

    public Integer getUsefulCnt() {
        return usefulCnt;
    }

    public void setUsefulCnt(Integer usefulCnt) {
        this.usefulCnt = usefulCnt;
    }

    public Integer getReplyCnt() {
        return replyCnt;
    }

    public void setReplyCnt(Integer replyCnt) {
        this.replyCnt = replyCnt;
    }

    public String getCreateTime() {
        return createTime;
    }

    public void setCreateTime(String createTime) {
        this.createTime = createTime;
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

    public Integer getDeleted() {
        return deleted;
    }

    public void setDeleted(Integer deleted) {
        this.deleted = deleted;
    }

    public Boolean getCanRestore() {
        return canRestore;
    }

    public void setCanRestore(Boolean canRestore) {
        this.canRestore = canRestore;
    }

    public List<ReviewReplyVO> getReplies() {
        return replies;
    }

    public void setReplies(List<ReviewReplyVO> replies) {
        this.replies = replies;
    }
}
