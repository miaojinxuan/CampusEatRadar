package com.fugs.eat.service.impl;

import com.fugs.eat.entity.ContentModeration;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.mapper.ContentModerationMapper;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.StallMapper;
import com.fugs.eat.mapper.SysUserMapper;
import com.fugs.eat.moderation.ContentNormalizer;
import com.fugs.eat.moderation.ModerationContext;
import com.fugs.eat.moderation.ModerationDecision;
import com.fugs.eat.moderation.ModerationDecisionPolicy;
import com.fugs.eat.moderation.ModerationHit;
import com.fugs.eat.moderation.ModerationResult;
import com.fugs.eat.moderation.ModerationRuleEngine;
import com.fugs.eat.moderation.ModerationSource;
import com.fugs.eat.moderation.ModerationTargetType;
import com.fugs.eat.service.ContentModerationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * 本地规则审核编排：查账号上下文 → 纯函数打分 → 按渠道阈值决策 → 落审核记录。
 * 引擎异常时降级为人工，绝不自动通过。
 */
@Service
public class ContentModerationServiceImpl implements ContentModerationService {

    @Value("${moderation.auto.enabled:true}")
    private boolean autoEnabled;

    @Value("${moderation.bottle.pass-threshold:30}")
    private int bottlePass;

    @Value("${moderation.bottle.reject-threshold:70}")
    private int bottleReject;

    @Value("${moderation.reply.pass-threshold:40}")
    private int replyPass;

    @Value("${moderation.reply.reject-threshold:70}")
    private int replyReject;

    @Value("${moderation.review.pass-threshold:30}")
    private int reviewPass;

    @Value("${moderation.review.reject-threshold:75}")
    private int reviewReject;

    @Value("${moderation.review-reply.pass-threshold:40}")
    private int reviewReplyPass;

    @Value("${moderation.review-reply.reject-threshold:70}")
    private int reviewReplyReject;

    @Value("${moderation.new-user-days:7}")
    private int newUserDays;

    @Value("${moderation.low-credit:80}")
    private int lowCredit;

    @Value("${moderation.engine.version:r1}")
    private String engineVersion;

    @Autowired
    private ContentModerationMapper moderationMapper;

    @Autowired
    private SysUserMapper sysUserMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private StallMapper stallMapper;

    @Override
    public ModerationResult moderate(ModerationTargetType type, Long userId, String content,
                                     Long dishId, Long stallId) {
        String normalized = ContentNormalizer.normalize(content);
        if (normalized.isEmpty()) {
            ModerationResult result = new ModerationResult();
            result.setScore(0);
            result.setDecision(ModerationDecision.PASS);
            result.setReason("无文本内容");
            result.setEngineVersion(engineVersion);
            return result;
        }
        try {
            ModerationContext ctx = buildContext(type, userId, dishId, stallId);
            ctx.setExactDuplicate(isDuplicate(normalized));
            ModerationResult result = ModerationRuleEngine.evaluate(content, normalized, ctx);
            result.setEngineVersion(engineVersion);
            result.setDecision(decide(type, result, ctx));
            result.setReason(result.hitText());
            if (!autoEnabled) {
                result.setDecision(ModerationDecision.MANUAL);
            }
            return result;
        } catch (Exception e) {
            ModerationResult fallback = ModerationResult.manual(100, engineVersion);
            fallback.setReason("审核引擎异常，转人工");
            return fallback;
        }
    }

    @Override
    public void record(ModerationTargetType type, Long targetId, Long userId, String content,
                       ModerationResult result, ModerationSource source) {
        try {
            ContentModeration record = new ContentModeration();
            record.setTargetType(type.getCode());
            record.setTargetId(targetId);
            record.setUserId(userId);
            record.setContentHash(ContentNormalizer.hash(ContentNormalizer.normalize(content)));
            record.setRiskScore(result.getScore());
            record.setDecision(result.getDecision().getCode());
            record.setSource(source.getCode());
            record.setRuleHits(toJson(result));
            record.setReason(result.getReason());
            record.setEngineVersion(result.getEngineVersion() == null ? engineVersion : result.getEngineVersion());
            moderationMapper.upsert(record);
        } catch (Exception e) {
            // 审核记录失败不阻断业务，后台仍可通过业务表 risk_score 看到分数
        }
    }

    @Override
    public void markAppeal(ModerationTargetType type, Long targetId, Long userId, String content) {
        ModerationResult result = moderate(type, userId, content, null, null);
        result.setDecision(ModerationDecision.MANUAL);
        result.setReason("作者申诉，转人工复审");
        record(type, targetId, userId, content, result, ModerationSource.APPEAL);
    }

    private ModerationDecision decide(ModerationTargetType type, ModerationResult result, ModerationContext ctx) {
        boolean hardBlock = false;
        for (ModerationHit hit : result.getHits()) {
            if (hit.isHardBlock()) {
                hardBlock = true;
                break;
            }
        }
        boolean newUser = ctx.getAccountAgeDays() < newUserDays || ctx.getCredit() < lowCredit;
        return ModerationDecisionPolicy.decide(type, result.getScore(), hardBlock, newUser,
                passThreshold(type), rejectThreshold(type));
    }

    private ModerationContext buildContext(ModerationTargetType type, Long userId, Long dishId, Long stallId) {
        ModerationContext ctx = new ModerationContext();
        ctx.setTargetType(type);
        ctx.setUserId(userId);
        SysUser user = userId == null ? null : sysUserMapper.selectById(userId);
        if (user != null) {
            if (user.getCreateTime() != null) {
                ctx.setAccountAgeDays(Math.max(0,
                        Duration.between(user.getCreateTime(), LocalDateTime.now()).toDays()));
            }
            if (user.getCredit() != null) {
                ctx.setCredit(user.getCredit());
            }
        }
        LocalDateTime now = LocalDateTime.now();
        ctx.setRecentViolations(moderationMapper.countViolations(userId, now.minusDays(30)));
        ctx.setRecentPosts(moderationMapper.countRecentPosts(userId, now.minusHours(1)));
        if (dishId != null) {
            Dish dish = dishMapper.selectById(dishId);
            if (dish != null && dish.getName() != null) {
                ctx.getPositiveWords().add(dish.getName());
            }
        }
        if (stallId != null) {
            Stall stall = stallMapper.selectById(stallId);
            if (stall != null && stall.getName() != null) {
                ctx.getPositiveWords().add(stall.getName());
            }
        }
        ctx.getPositiveWords().add("食堂");
        ctx.getPositiveWords().add("档口");
        return ctx;
    }

    private boolean isDuplicate(String normalized) {
        String hash = ContentNormalizer.hash(normalized);
        return moderationMapper.countByHash(hash, LocalDateTime.now().minusDays(7)) > 0;
    }

    private int passThreshold(ModerationTargetType type) {
        switch (type) {
            case BOTTLE:
                return bottlePass;
            case BOTTLE_REPLY:
                return replyPass;
            case REVIEW:
                return reviewPass;
            case REVIEW_REPLY:
                return reviewReplyPass;
            default:
                return bottlePass;
        }
    }

    private int rejectThreshold(ModerationTargetType type) {
        switch (type) {
            case BOTTLE:
                return bottleReject;
            case BOTTLE_REPLY:
                return replyReject;
            case REVIEW:
                return reviewReject;
            case REVIEW_REPLY:
                return reviewReplyReject;
            default:
                return bottleReject;
        }
    }

    /** rule_hits 存 JSON 字符串数组；规则名是内部常量，只需转义反斜杠和引号。 */
    private String toJson(ModerationResult result) {
        StringBuilder sb = new StringBuilder("[");
        for (ModerationHit hit : result.getHits()) {
            if (sb.length() > 1) {
                sb.append(",");
            }
            String text = hit.toText().replace("\\", "\\\\").replace("\"", "\\\"");
            sb.append("\"").append(text).append("\"");
        }
        return sb.append("]").toString();
    }
}
