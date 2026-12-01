package com.fugs.eat.mapper;

import com.fugs.eat.vo.CanteenStatVO;
import com.fugs.eat.vo.PickTopVO;
import com.fugs.eat.vo.ScoreDistVO;
import com.fugs.eat.vo.TrendVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 统计查询：全部在 SQL 里 GROUP BY，Java 侧只做展示转换。
 */
public interface StatMapper {

    List<CanteenStatVO> selectCanteenAvg();

    /** 近 14 天，缺失日期补 0。 */
    List<TrendVO> selectTrend();

    /** 近 7 天被摇中次数 Top N，排除“不喜欢”。 */
    List<PickTopVO> selectPickTop(@Param("limit") int limit);

    /** 1-5 星分布，缺失星级补 0。 */
    List<ScoreDistVO> selectScoreDist(@Param("dishId") Long dishId);
}
