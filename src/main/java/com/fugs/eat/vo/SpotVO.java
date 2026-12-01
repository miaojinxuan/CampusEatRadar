package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.List;

/**
 * 宝藏列表 / 详情 / 后台审核共用的展示对象。
 */
@Data
public class SpotVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private String name;
    private Integer category;
    private String categoryDesc;
    private Integer areaType;
    private String areaTypeDesc;
    private String address;
    private String landmark;
    private BigDecimal lat;
    private BigDecimal lng;
    private BigDecimal priceAvg;
    private String openTime;
    private String coverUrl;
    private String reason;
    private Integer status;
    private String statusDesc;
    private String rejectReason;
    private Integer wantCnt;
    private Integer beenCnt;
    private String createTime;

    private Long submitterId;
    private String submitterName;

    /** 详情页图片；列表页为空 */
    private List<String> images;
    /** 当前用户投票：1 想去 / 2 吃过 / null 未投 */
    private Integer myVote;
    /** 后台审核时的相似记录提示 */
    private List<SpotVO> similar;
}
