package com.fugs.eat.mapper;

import com.fugs.eat.entity.Canteen;

import java.util.List;

public interface CanteenMapper {

    List<Canteen> selectEnabled();
}
