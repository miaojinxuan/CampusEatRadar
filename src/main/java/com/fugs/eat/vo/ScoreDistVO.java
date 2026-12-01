package com.fugs.eat.vo;

import java.io.Serializable;

/**
 * 评分分布：1-5 星各自条数。
 */
public class ScoreDistVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Integer score;
    private Integer cnt;

    public Integer getScore() {
        return score;
    }

    public void setScore(Integer score) {
        this.score = score;
    }

    public Integer getCnt() {
        return cnt;
    }

    public void setCnt(Integer cnt) {
        this.cnt = cnt;
    }
}
