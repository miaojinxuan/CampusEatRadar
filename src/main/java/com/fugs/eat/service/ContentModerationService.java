package com.fugs.eat.service;

import com.fugs.eat.moderation.ModerationResult;
import com.fugs.eat.moderation.ModerationSource;
import com.fugs.eat.moderation.ModerationTargetType;

/**
 * 内容自动审核：规则打分、三档决策与审核记录。
 */
public interface ContentModerationService {

    /**
     * 计算风险分与决策。
     *
     * @param dishId  评价/瓶子关联菜品，可空
     * @param stallId 关联档口，可空
     */
    ModerationResult moderate(ModerationTargetType type, Long userId, String content,
                              Long dishId, Long stallId);

    /** 业务落库后写入/更新审核记录。 */
    void record(ModerationTargetType type, Long targetId, Long userId, String content,
                ModerationResult result, ModerationSource source);

    /** 申诉：重新算分但强制转人工，等待管理员处理。 */
    void markAppeal(ModerationTargetType type, Long targetId, Long userId, String content);
}
