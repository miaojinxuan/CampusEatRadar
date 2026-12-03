package com.fugs.eat.mapper;

import com.fugs.eat.entity.FoodSpotImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 宝藏图片表数据访问：批量插入与按投稿查询。
 */
public interface FoodSpotImageMapper {

    int batchInsert(@Param("list") List<FoodSpotImage> list);

    List<String> selectUrls(@Param("spotId") Long spotId);

    int copyToTarget(@Param("oldId") Long oldId, @Param("targetId") Long targetId);

    int deleteBySpotId(@Param("spotId") Long spotId);
}
