package com.fugs.eat.algorithm;

/**
 * 画像通用口径：90 天半衰期与置信度分档。纯函数，便于单测。
 */
public final class TasteWeight {

    /** 90 天半衰期：w = base × 0.5 ^ (days / 90)。 */
    public static double decay(double base, long days) {
        long safeDays = Math.max(days, 0);
        return base * Math.pow(0.5, safeDays / 90.0);
    }

    /** 置信度：<5 生成中 / 5–19 初步 / 20–49 稳定 / ≥50 完整。 */
    public static int confidence(int dataCount) {
        if (dataCount < 5) {
            return 0;
        }
        if (dataCount < 20) {
            return 1;
        }
        return dataCount < 50 ? 2 : 3;
    }

    public static String confidenceDesc(int confidence) {
        switch (confidence) {
            case 0:
                return "画像生成中";
            case 1:
                return "初步画像";
            case 2:
                return "稳定画像";
            case 3:
                return "完整画像";
            default:
                return "";
        }
    }

    private TasteWeight() {
    }
}
