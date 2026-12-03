package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 评价可信度计算行：审核风险分、社区反馈、信用分与账号年龄。
 */
@Data
public class ReviewTrustRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long reviewId;
    private Long userId;
    private Integer riskScore;
    private Integer reportCnt;
    private Integer usefulCnt;
    private Integer credit;
    private Integer registerDays;
}
