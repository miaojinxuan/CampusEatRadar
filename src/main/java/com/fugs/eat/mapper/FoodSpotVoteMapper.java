package com.fugs.eat.mapper;

import com.fugs.eat.entity.FoodSpotVote;
import org.apache.ibatis.annotations.Param;

/**
 * 宝藏投票表数据访问：按用户与投稿查询、投票与切换。
 */
public interface FoodSpotVoteMapper {

    FoodSpotVote selectByUserAndSpot(@Param("userId") Long userId, @Param("spotId") Long spotId);

    int insert(FoodSpotVote vote);

    int updateType(@Param("id") Long id, @Param("voteType") Integer voteType);

    int deleteById(@Param("id") Long id);

    int copyToTarget(@Param("oldId") Long oldId, @Param("targetId") Long targetId);

    int deleteBySpotId(@Param("spotId") Long spotId);
}
