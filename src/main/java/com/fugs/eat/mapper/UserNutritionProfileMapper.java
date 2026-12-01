package com.fugs.eat.mapper;

import com.fugs.eat.entity.UserNutritionProfile;
import org.apache.ibatis.annotations.Param;

/**
 * M12 用户营养档案（user_id 主键）。
 */
public interface UserNutritionProfileMapper {

    /** 按用户读取档案，未设置返回 null。 */
    UserNutritionProfile selectByUserId(@Param("userId") Long userId);

    /** 新增或覆盖更新目标值。 */
    int upsert(UserNutritionProfile profile);
}
