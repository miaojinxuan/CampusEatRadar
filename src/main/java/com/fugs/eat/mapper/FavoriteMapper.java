package com.fugs.eat.mapper;

import com.fugs.eat.entity.Favorite;
import com.fugs.eat.vo.DishCardVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface FavoriteMapper {

    /** 重复收藏靠 uk_user_dish 忽略，返回实际新增行数。 */
    int insertIgnore(Favorite favorite);

    int delete(@Param("userId") Long userId, @Param("dishId") Long dishId);

    int countByUser(@Param("userId") Long userId);

    int countByUserAndDish(@Param("userId") Long userId, @Param("dishId") Long dishId);

    /** 收藏列表直接复用菜品卡片 VO，按收藏时间倒序。 */
    List<DishCardVO> selectDishesByUser(@Param("userId") Long userId);
}
