package com.fugs.eat.mapper;

import com.fugs.eat.dto.TasteEventDTO;
import com.fugs.eat.entity.UserTasteProfile;
import com.fugs.eat.vo.TastePersonaDistVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 干饭画像快照与行为聚合。
 */
public interface UserTasteProfileMapper {

    UserTasteProfile selectByUserId(@Param("userId") Long userId);

    /** 快照写入：存在则更新，hidden 保留用户选择，version 自增。 */
    int upsert(UserTasteProfile profile);

    int updateHidden(@Param("userId") Long userId, @Param("hidden") Integer hidden);

    /** 180 天窗口内五类行为事件，一次 UNION 查完。 */
    List<TasteEventDTO> selectEvents(@Param("userId") Long userId,
                                     @Param("since") LocalDateTime since);

    /** 近 N 天有行为的用户，按 user_id 升序分页，供每日全量重算。 */
    List<Long> selectActiveUserIds(@Param("since") LocalDateTime since,
                                   @Param("offset") int offset,
                                   @Param("limit") int limit);

    /** 全校人格分布：只统计 8 个人格主标签，且只统计公开画像。 */
    List<TastePersonaDistVO> selectPersonaDistribution(@Param("names") List<String> names,
                                                       @Param("limit") int limit);

    int countVisiblePersonaUsers();
}
