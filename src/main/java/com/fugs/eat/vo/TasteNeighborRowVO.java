package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 公开口味画像候选行：只取相似度计算需要的字段，不包含隐私信息。
 */
@Data
public class TasteNeighborRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String nickname;
    private String personaName;
    /** 六维雷达 JSON 数组。 */
    private String radar;
    /** Top 标签 JSON 数组。 */
    private String topTags;
    private Integer confidence;
}
