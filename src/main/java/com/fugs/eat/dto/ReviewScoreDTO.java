package com.fugs.eat.dto;

import java.time.LocalDateTime;

/**
 * 单条有效评价的分数与时间，供时间衰减加权计算使用。
 */
public class ReviewScoreDTO {

    private Integer scoreOverall;
    private LocalDateTime createTime;

    public Integer getScoreOverall() {
        return scoreOverall;
    }

    public void setScoreOverall(Integer scoreOverall) {
        this.scoreOverall = scoreOverall;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
