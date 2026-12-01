package com.fugs.eat.mapper;

import com.fugs.eat.vo.RankItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface RankMapper {

    /**
     * @param type       rating 口碑 / hot 热度 / value 性价比（白名单，XML 里 choose）
     * @param limit      返回条数
     * @param minReviews 口碑/性价比榜的最小有效评价数
     */
    List<RankItemVO> selectRank(@Param("type") String type,
                                @Param("limit") int limit,
                                @Param("minReviews") int minReviews);
}
