package com.fugs.eat.converter;

import com.fugs.eat.common.enums.DishStatusEnum;
import com.fugs.eat.common.enums.MealTypeEnum;
import com.fugs.eat.common.enums.MeatTypeEnum;
import com.fugs.eat.common.enums.SpicyLevelEnum;
import com.fugs.eat.vo.DishCardVO;

/**
 * 菜品 VO 的描述字段统一在这里补，JSP 不再写 c:choose。
 */
public final class DishConverter {

    private DishConverter() {
    }

    public static <T extends DishCardVO> T decorate(T vo) {
        if (vo == null) {
            return null;
        }
        MealTypeEnum meal = MealTypeEnum.fromCode(vo.getMealType());
        vo.setMealTypeDesc(meal == null ? "" : meal.getDesc());

        MeatTypeEnum meat = MeatTypeEnum.fromCode(vo.getMeatType());
        vo.setMeatTypeDesc(meat == null ? "" : meat.getDesc());

        SpicyLevelEnum spicy = SpicyLevelEnum.fromCode(vo.getSpicyLevel());
        vo.setSpicyDesc(spicy == null ? "" : spicy.getDesc());

        DishStatusEnum status = DishStatusEnum.fromCode(vo.getStatus());
        vo.setStatusDesc(status == null ? "" : status.getDesc());
        return vo;
    }
}
