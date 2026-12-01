package com.fugs.eat.mapper;

import com.fugs.eat.entity.DriftBottlePick;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;

/**
 * 捞瓶记录：唯一键防重复分发，同时记录今天是否已捞。
 */
public interface DriftBottlePickMapper {

    int insertIgnore(DriftBottlePick pick);

    int countByUserAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    int markActed(@Param("bottleId") Long bottleId,
                  @Param("userId") Long userId,
                  @Param("acted") Integer acted);

    /** 当前用户对某瓶的动作，未捞过返回 null。 */
    Integer selectActed(@Param("bottleId") Long bottleId, @Param("userId") Long userId);
}
