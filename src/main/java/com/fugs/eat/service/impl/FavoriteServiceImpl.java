package com.fugs.eat.service.impl;

import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.converter.DishConverter;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.entity.Favorite;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.FavoriteMapper;
import com.fugs.eat.service.FavoriteService;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.LoginUserVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 菜品收藏服务。
 * <p>
 * 收藏/取消均为幂等操作（insert ignore、按条件删除），重复调用不报错。
 * 依赖表：favorite、dish。
 */
@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private TasteProfileService tasteProfileService;

    /**
     * 收藏菜品：菜品需存在且未下架（status=0 视为下架）。
     * 使用 insert ignore 保证重复收藏幂等；成功返回 true 表示已收藏。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean add(Long dishId, LoginUserVO user) {
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null || (dish.getStatus() != null && dish.getStatus() == 0)) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在或已下架");
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(user.getId());
        favorite.setDishId(dishId);
        favoriteMapper.insertIgnore(favorite);
        tasteProfileService.markDirty(user.getId());
        return true;
    }

    /** 取消收藏，删除不存在也不报错；返回 false 表示当前未收藏。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean remove(Long dishId, LoginUserVO user) {
        favoriteMapper.delete(user.getId(), dishId);
        tasteProfileService.markDirty(user.getId());
        return false;
    }

    /** 是否已收藏；任一参数为空直接返回 false，避免无意义查询。 */
    @Override
    public boolean isFavorited(Long dishId, Long userId) {
        return dishId != null && userId != null
                && favoriteMapper.countByUserAndDish(userId, dishId) > 0;
    }

    @Override
    public int count(Long userId) {
        return favoriteMapper.countByUser(userId);
    }

    @Override
    public List<DishCardVO> list(Long userId) {
        return favoriteMapper.selectDishesByUser(userId);
    }

    @Override
    public Set<Long> favoritedIds(Long userId, List<Long> dishIds) {
        if (userId == null || dishIds == null || dishIds.isEmpty()) {
            return Collections.emptySet();
        }
        return new HashSet<>(favoriteMapper.selectFavoritedDishIds(userId, dishIds));
    }

    /** 收藏页分页：复用收藏列表 SQL，按收藏时间倒序；每页 20 条。 */
    @Override
    public PageResult<DishCardVO> page(Long userId, int pageNum) {
        int safePage = Math.max(pageNum, 1);
        int pageSize = 20;
        PageHelper.startPage(safePage, pageSize);
        List<DishCardVO> rows = favoriteMapper.selectDishesByUser(userId);
        PageInfo<DishCardVO> pageInfo = new PageInfo<>(rows);

        List<DishCardVO> list = new ArrayList<>(rows.size());
        for (DishCardVO row : rows) {
            row.setFavorited(true);
            list.add(DishConverter.decorate(row));
        }
        return PageResult.of(pageInfo.getTotal(), safePage, pageSize, list);
    }
}
