package com.fugs.eat.entity;

import java.time.LocalDateTime;

/**
 * 用户收藏的菜品，uk_user_dish 保证同一用户同一菜品只有一条。
 */
public class Favorite {

    private Long id;
    private Long userId;
    private Long dishId;
    private LocalDateTime createTime;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Long getDishId() {
        return dishId;
    }

    public void setDishId(Long dishId) {
        this.dishId = dishId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }
}
