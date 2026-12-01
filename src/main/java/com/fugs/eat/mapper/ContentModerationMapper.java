package com.fugs.eat.mapper;

import com.fugs.eat.entity.ContentModeration;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;

/**
 * 审核记录：幂等写入、重复内容与用户风险上下文查询。
 */
public interface ContentModerationMapper {

    /** 同一目标重复审核时更新最近一次结果。 */
    int upsert(ContentModeration record);

    /** 全局近 N 天是否存在相同内容哈希。 */
    int countByHash(@Param("hash") String hash, @Param("since") LocalDateTime since);

    /** 近 N 天自动驳回次数。 */
    int countViolations(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    /** 近 N 天提交次数。 */
    int countRecentPosts(@Param("userId") Long userId, @Param("since") LocalDateTime since);

    String selectReason(@Param("targetType") Integer targetType, @Param("targetId") Long targetId);
}
