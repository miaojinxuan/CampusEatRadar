package com.fugs.eat.algorithm;

import com.fugs.eat.dto.TasteAggregateDTO;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 干饭人格与趣味标签的纯函数。
 * 八型人格按固定顺序命中第一条，保证结果可解释、可复算；dataCount < 5 只返回“画像生成中”。
 */
public final class TastePersonaClassifier {

    public static final String CODE_GENERATING = "generating";
    public static final String CODE_NIGHT = "night";
    public static final String CODE_DIET = "diet";
    public static final String CODE_SPICY = "spicy";
    public static final String CODE_LIGHT = "light";
    public static final String CODE_VALUE = "value";
    public static final String CODE_NOVELTY = "novelty";
    public static final String CODE_CARB = "carb";
    public static final String CODE_BALANCED = "balanced";

    /** 8 个人格主标签，人格分布与副标签去重都以此为准。 */
    public static final Set<String> PERSONA_TAG_NAMES = Collections.unmodifiableSet(
            new LinkedHashSet<>(Arrays.asList(
                    "夜宵常驻民", "减脂气氛组", "无辣不欢", "清淡养生",
                    "9.9 战神", "新菜尝鲜官", "碳水永动机", "光盘行动派")));

    /**
     * 人格 + 主标签 + 数字依据。
     */
    public static Persona classify(TasteAggregateDTO a) {
        int dataCount = a == null ? 0 : a.getDataCount();
        if (dataCount < 5) {
            return new Persona(CODE_GENERATING, "画像生成中", null,
                    "再记录 " + Math.max(0, 5 - dataCount) + " 餐就能解锁");
        }
        if (a.getNightRatio() >= 0.3) {
            return new Persona(CODE_NIGHT, "夜宵选手", "夜宵常驻民",
                    "夜间（21:00–02:00）行为占 " + pct(a.getNightRatio()) + "，夜宵是你的主场");
        }
        if (containsInTop3(a.getTopTags(), "减脂")
                || (a.getKcalAvg() != null && a.getKcalAvg() <= 500)) {
            String reason = containsInTop3(a.getTopTags(), "减脂")
                    ? "「减脂」标签进入 Top3"
                    : "单次热量均值约 " + a.getKcalAvg() + " kcal";
            return new Persona(CODE_DIET, "减脂自律", "减脂气氛组", reason + "，自律是干饭的底色");
        }
        if (a.getSpicyAvg() != null && a.getSpicyAvg() >= 2.2) {
            return new Persona(CODE_SPICY, "辣味猎手", "无辣不欢",
                    "辣度加权均值 " + one(a.getSpicyAvg()) + " / 3，无辣不欢");
        }
        if (a.getSpicyAvg() != null && a.getSpicyAvg() <= 0.8) {
            return new Persona(CODE_LIGHT, "清淡养生", "清淡养生",
                    "辣度加权均值 " + one(a.getSpicyAvg()) + " / 3，偏爱清淡");
        }
        if (a.getPriceAvg() != null && a.getPriceAvg() <= 10) {
            return new Persona(CODE_VALUE, "性价比战士", "9.9 战神",
                    "客单价加权均值 " + one(a.getPriceAvg()) + " 元，性价比优先");
        }
        if (a.getNovelty() >= 0.6) {
            return new Persona(CODE_NOVELTY, "尝鲜探险家", "新菜尝鲜官",
                    "尝鲜度 " + one(a.getNovelty()) + "（不同菜品 " + a.getDistinctDishCount()
                            + " / 行为 " + a.getDataCount() + "）");
        }
        if (a.getCarbTagRatio() >= 0.3) {
            return new Persona(CODE_CARB, "碳水信徒", "碳水永动机",
                    "「面食控 / 米饭党」权重占 " + pct(a.getCarbTagRatio()));
        }
        return new Persona(CODE_BALANCED, "均衡食客", "光盘行动派",
                "各维度比较均衡，没有单项特别突出");
    }

    /**
     * 趣味标签：主标签在首位，再按行为与雷达补最多 5 个副标签。
     * 人格主标签不会作为副标签重复出现，保证人格分布可直接按标签聚合。
     */
    public static List<String> selectFunTags(TasteAggregateDTO a, Persona persona) {
        List<String> tags = new ArrayList<>();
        if (persona == null || persona.getTag() == null || a == null || a.getDataCount() < 5) {
            return tags;
        }
        add(tags, persona.getTag());

        if (a.getSpicyAvg() != null) {
            if (a.getSpicyAvg() >= 2.0) {
                add(tags, "无辣不欢");
            }
            if (a.getSpicyAvg() >= 2.5) {
                add(tags, "重口爱好者");
            }
            if (a.getSpicyAvg() <= 0.8) {
                add(tags, "清淡养生");
            }
        }
        if (a.getSweetTagRatio() > 0.05) {
            add(tags, "甜党本党");
        }
        if (a.getSourSweetTagRatio() > 0.05) {
            add(tags, "酸甜口");
        }
        if (a.getMeatRatio() >= 0.5) {
            add(tags, "加个鸡腿");
        }
        if (a.getProteinRatio() >= 0.5) {
            add(tags, "蛋白质信徒");
        }
        if (a.getPriceAvg() != null) {
            if (a.getPriceAvg() <= 10) {
                add(tags, "9.9 战神");
            } else if (a.getPriceAvg() <= 13) {
                add(tags, "性价比猎手");
            }
        }
        if (a.getHighPriceRatio() >= 0.1) {
            add(tags, "偶尔奢侈一把");
        }
        if (a.getNightRatio() >= 0.3) {
            add(tags, "夜宵常驻民");
        }
        if (a.getBreakfastRatio() >= 0.3) {
            add(tags, "早八干饭人");
        }
        if (a.getLunchRatio() >= 0.5) {
            add(tags, "窗口排队王");
        }
        if (a.getOffPeakRatio() >= 0.4) {
            add(tags, "错峰干饭人");
        }
        double peak = Math.max(Math.max(a.getBreakfastRatio(), a.getLunchRatio()),
                Math.max(a.getDinnerRatio(), a.getNightRatio()));
        if (a.getDataCount() >= 20 && peak >= 0.6) {
            add(tags, "饭点精确到分");
        }
        if (a.getDistinctCanteenCount() >= 2) {
            add(tags, "食堂考古学家");
        }
        if (a.getNovelty() >= 0.6) {
            add(tags, "新菜尝鲜官");
        }
        if (a.getCarbTagRatio() >= 0.3) {
            add(tags, "碳水永动机");
        }
        if (a.getDietTagRatio() > 0.05) {
            add(tags, "减脂气氛组");
        }
        if (a.getDataCount() > 0 && a.getPickEatenCount() * 1.0 / a.getDataCount() >= 0.3) {
            add(tags, "光盘行动派");
        }
        return tags;
    }

    private static void add(List<String> tags, String name) {
        if (tags.size() >= 6 || name == null || tags.contains(name)) {
            return;
        }
        // 人格主标签只保留在首位，避免同一用户出现两个“人格标签”
        if (!tags.isEmpty() && PERSONA_TAG_NAMES.contains(name)) {
            return;
        }
        tags.add(name);
    }

    private static boolean containsInTop3(List<String> topTags, String name) {
        if (topTags == null) {
            return false;
        }
        int limit = Math.min(3, topTags.size());
        return topTags.subList(0, limit).contains(name);
    }

    private static String pct(double ratio) {
        return String.format(Locale.ROOT, "%.0f%%", ratio * 100);
    }

    private static String one(double value) {
        return String.format(Locale.ROOT, "%.1f", value);
    }

    public static final class Persona {

        private final String code;
        private final String name;
        private final String tag;
        private final String reason;

        public Persona(String code, String name, String tag, String reason) {
            this.code = code;
            this.name = name;
            this.tag = tag;
            this.reason = reason;
        }

        public String getCode() {
            return code;
        }

        public String getName() {
            return name;
        }

        public String getTag() {
            return tag;
        }

        public String getReason() {
            return reason;
        }
    }

    private TastePersonaClassifier() {
    }
}
