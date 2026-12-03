package com.fugs.eat.mapper;

import com.fugs.eat.entity.Canteen;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 食堂表数据访问：启用列表与详情查询。
 */
public interface CanteenMapper {

    List<Canteen> selectEnabled();

    Canteen selectById(@Param("id") Integer id);
}
