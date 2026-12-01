package com.fugs.eat.moderation;

import java.util.ArrayList;
import java.util.List;

/**
 * 自动审核结果：风险分、决策、命中规则与引擎版本。
 */
public class ModerationResult {

    private int score;
    private ModerationDecision decision;
    private String reason;
    private String engineVersion;
    private final List<ModerationHit> hits = new ArrayList<>();

    public static ModerationResult manual(int score, String engineVersion) {
        ModerationResult result = new ModerationResult();
        result.score = score;
        result.decision = ModerationDecision.MANUAL;
        result.engineVersion = engineVersion;
        return result;
    }

    public int getScore() {
        return score;
    }

    public void setScore(int score) {
        this.score = score;
    }

    public ModerationDecision getDecision() {
        return decision;
    }

    public void setDecision(ModerationDecision decision) {
        this.decision = decision;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }

    public String getEngineVersion() {
        return engineVersion;
    }

    public void setEngineVersion(String engineVersion) {
        this.engineVersion = engineVersion;
    }

    public List<ModerationHit> getHits() {
        return hits;
    }

    public void addHit(String rule, int score, boolean hardBlock) {
        hits.add(new ModerationHit(rule, score, hardBlock));
    }

    /** 命中规则拼接成短文本，最多 200 字，写入 content_moderation.reason。 */
    public String hitText() {
        if (hits.isEmpty()) {
            return "未命中风险规则";
        }
        StringBuilder sb = new StringBuilder();
        for (ModerationHit hit : hits) {
            if (sb.length() > 0) {
                sb.append("；");
            }
            sb.append(hit.toText());
            if (sb.length() > 180) {
                break;
            }
        }
        return sb.length() > 200 ? sb.substring(0, 200) : sb.toString();
    }
}
