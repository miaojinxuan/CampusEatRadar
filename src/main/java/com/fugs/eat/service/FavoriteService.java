package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.LoginUserVO;

import java.util.List;
import java.util.Set;

public interface FavoriteService {

    /** 收藏（幂等）：菜品存在且在售时返回 true。 */
    boolean add(Long dishId, LoginUserVO user);

    /** 取消收藏（幂等）：无论原本是否存在都返回 false。 */
    boolean remove(Long dishId, LoginUserVO user);

    boolean isFavorited(Long dishId, Long userId);

    int count(Long userId);

    List<DishCardVO> list(Long userId);

    /** 批量判断哪些菜品已被收藏，供列表页一次回填，避免逐条查询。 */
    Set<Long> favoritedIds(Long userId, List<Long> dishIds);

    /** 收藏页分页：按收藏时间倒序，每页 20 条。 */
    PageResult<DishCardVO> page(Long userId, int pageNum);
}
