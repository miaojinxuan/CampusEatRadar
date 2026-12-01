package com.fugs.eat.dto;

import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 画像聚合结果，作为人格分类与雷达计算的纯函数入参。
 * 由 TasteProfileServiceImpl 从原始事件累加得到，所有比例均为 0~1。
 */
@Data
public class TasteAggregateDTO {

    private int dataCount;
    /** 事件权重总和（每个事件只计一次，用于标签占比分母） */
    private double totalWeight;
    private Double spicyAvg;
    private Double priceAvg;
    private Double kcalAvg;
    private double meatRatio;
    private double nightRatio;
    private double novelty;

    private double lightTagRatio;
    private double dietTagRatio;
    private double carbTagRatio;
    private double sweetTagRatio;
    private double sourSweetTagRatio;

    private double breakfastRatio;
    private double lunchRatio;
    private double dinnerRatio;
    private double offPeakRatio;
    private double proteinRatio;
    /** 单价 ≥ 25 元的事件占比，用于“偶尔奢侈一把” */
    private double highPriceRatio;

    private int distinctDishCount;
    private int distinctCanteenCount;
    private int pickEatenCount;

    /** 标签名 → 加权分，用于 Top6 与碳水占比 */
    private Map<String, Double> tagScores = new LinkedHashMap<>();
    private List<String> topTags = new ArrayList<>();
    private List<String> canteenTop = new ArrayList<>();
    /** 就餐时段计数：早餐/午餐/晚餐/夜宵 */
    private Map<String, Integer> mealTime = new LinkedHashMap<>();

    /** 输出：六维雷达（辣力/肉食/性价比/尝鲜/夜宵/健康） */
    private int[] radar;
    private int healthScore;
}
