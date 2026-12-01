package com.fugs.eat.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 干饭画像页面 / 接口出参。
 * hiddenView=true 表示对方未公开画像，此时不返回任何明细。
 */
@Data
public class TasteProfileVO {

    public static final String RADAR_LABELS = "辣力,肉食,性价比,尝鲜,夜宵,健康";

    private Long userId;
    private String nickname;
    private String avatarChar;
    private boolean self;
    private boolean hidden;
    private boolean hiddenView;
    private boolean generating;
    private int nextUnlock;

    private int dataCount;
    private int confidence;
    private String confidenceDesc;

    private String personaCode;
    private String personaName;
    private String personaReason;

    private Double spicyAvg;
    private Double priceAvg;
    private Integer kcalAvg;
    private Integer healthScore;
    private Double meatRatio;
    private Double nightRatio;
    private Double novelty;

    private String radarValues;
    private String radarLabels = RADAR_LABELS;

    /** 行为 Top6 标签（来自 tag_rel 权重） */
    private List<String> topTags = new ArrayList<>();
    /** 趣味人格标签（主标签在首位） */
    private List<TasteTagVO> funTags = new ArrayList<>();
    private List<String> canteenTop = new ArrayList<>();
    private Map<String, Integer> mealTime = new LinkedHashMap<>();
    private List<TastePersonaDistVO> distribution = new ArrayList<>();

    private String computedAt;
}
