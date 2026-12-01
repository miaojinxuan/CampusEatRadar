package com.fugs.eat.service;

import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.LoginUserVO;

import java.util.List;

public interface FavoriteService {

    /** 收藏（幂等）：菜品存在且在售时返回 true。 */
    boolean add(Long dishId, LoginUserVO user);

    /** 取消收藏（幂等）：无论原本是否存在都返回 false。 */
    boolean remove(Long dishId, LoginUserVO user);

    boolean isFavorited(Long dishId, Long userId);

    int count(Long userId);

    List<DishCardVO> list(Long userId);
}
