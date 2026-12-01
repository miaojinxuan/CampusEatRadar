package com.fugs.eat.algorithm;

/**
 * 贝叶斯加权评分（IMDb 加权平均）：
 * score = (v / (v + m)) * R + (m / (v + m)) * C
 *
 * 纯函数，不依赖 Spring，可直接在 JUnit 里验证。
 */
public final class BayesianScore {

    private BayesianScore() {
    }

    /**
     * @param vEff      有效样本量（时间衰减后可能为小数）
     * @param rWeighted 加权均分 R
     * @param c         基准分 C（同餐次均分）
     * @param m         先验样本量，越大越“不相信”少量评价
     */
    public static double calc(double vEff, double rWeighted, double c, double m) {
        if (vEff <= 0) {
            return 0;
        }
        double safeM = Math.max(m, 0);
        double total = vEff + safeM;
        return vEff / total * rWeighted + safeM / total * c;
    }
}
