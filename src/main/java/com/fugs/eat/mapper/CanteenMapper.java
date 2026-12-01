package com.fugs.eat.mapper;

import com.fugs.eat.entity.Canteen;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CanteenMapper {

    List<Canteen> selectEnabled();

    Canteen selectById(@Param("id") Integer id);
}
