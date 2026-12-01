package com.fugs.eat.algorithm;

import com.fugs.eat.dto.TasteAggregateDTO;

/**
 * 六维雷达纯函数：辣力、肉食、性价比、尝鲜、夜宵、健康。
 * 原始值归一化到 0~100 后，按 dataCount/20 向 50 收缩，样本少时不画极端图形。
 */
public final class TasteRadarCalculator {

    public static final int DIM_SPICY = 0;
    public static final int DIM_MEAT = 1;
    public static final int DIM_VALUE = 2;
    public static final int DIM_NOVELTY = 3;
    public static final int DIM_NIGHT = 4;
    public static final int DIM_HEALTH = 5;

    /**
     * 计算并返回最终六维（已收缩，0~100）。
     */
    public static int[] calculate(TasteAggregateDTO a) {
        int dataCount = a == null ? 0 : a.getDataCount();
        double[] raw = raw(a);
        int[] radar = new int[raw.length];
        for (int i = 0; i < raw.length; i++) {
            radar[i] = shrink(raw[i], dataCount);
        }
        return radar;
    }

    /**
     * 原始六维（未收缩），便于单测与页面解释。
     */
    public static double[] raw(TasteAggregateDTO a) {
        double[] raw = new double[6];
        if (a == null) {
            for (int i = 0; i < raw.length; i++) {
                raw[i] = 50;
            }
            return raw;
        }
        raw[DIM_SPICY] = a.getSpicyAvg() == null ? 50 : clamp(a.getSpicyAvg() / 3.0 * 100, 0, 100);
        raw[DIM_MEAT] = clamp(a.getMeatRatio() * 100, 0, 100);
        raw[DIM_VALUE] = a.getPriceAvg() == null
                ? 50
                : clamp((30 - a.getPriceAvg()) / 25.0 * 100, 0, 100);
        raw[DIM_NOVELTY] = clamp(Math.min(1, a.getNovelty()) * 100, 0, 100);
        raw[DIM_NIGHT] = clamp(Math.min(1, a.getNightRatio()) * 100, 0, 100);
        raw[DIM_HEALTH] = healthRaw(a);
        return raw;
    }

    /** 健康原始分：热量 900→0、400→100 线性，再按清淡/减脂/轻食标签 +0~15，封顶 100。 */
    public static double healthRaw(TasteAggregateDTO a) {
        if (a == null) {
            return 50;
        }
        double base;
        if (a.getKcalAvg() == null) {
            base = 50;
        } else {
            base = clamp((900 - a.getKcalAvg()) / 500.0 * 100, 0, 100);
        }
        double bonus = clamp(a.getLightTagRatio(), 0, 1) * 15;
        return clamp(base + bonus, 0, 100);
    }

    /** 收缩：k = min(1, dataCount / 20)，radar = 50 + (raw - 50) × k。 */
    public static int shrink(double raw, int dataCount) {
        double k = Math.min(1.0, Math.max(dataCount, 0) / 20.0);
        long value = Math.round(50 + (raw - 50) * k);
        return (int) Math.max(0, Math.min(100, value));
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private TasteRadarCalculator() {
    }
}
