package com.fugs.eat.mapper;

import com.fugs.eat.entity.Stall;
import com.fugs.eat.vo.StallOptionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StallMapper {

    List<StallOptionVO> selectOptions(@Param("canteenId") Integer canteenId);

    Stall selectById(@Param("id") Long id);

    /**
     * 回填档口冗余字段：在售菜品数与均分。
     */
    int refreshAggregate(@Param("stallId") Long stallId);
}
