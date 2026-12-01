package com.fugs.eat.mapper;

import com.fugs.eat.entity.FoodSpotImage;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FoodSpotImageMapper {

    int batchInsert(@Param("list") List<FoodSpotImage> list);

    List<String> selectUrls(@Param("spotId") Long spotId);

    int copyToTarget(@Param("oldId") Long oldId, @Param("targetId") Long targetId);

    int deleteBySpotId(@Param("spotId") Long spotId);
}
