package com.fugs.eat.vo;

import com.fugs.eat.algorithm.PickType;

import java.time.LocalDateTime;

/**
 * 摇一摇的短期类型历史，只存在本机内存，不落库。
 */
public class PickHistoryItem {

    private final PickType type;
    private final Long dishId;
    private final Long stallId;
    private final Integer mealType;
    private final LocalDateTime pickedAt;

    public PickHistoryItem(PickType type, Long dishId, Long stallId, Integer mealType) {
        this.type = type;
        this.dishId = dishId;
        this.stallId = stallId;
        this.mealType = mealType;
        this.pickedAt = LocalDateTime.now();
    }

    public PickType getType() {
        return type;
    }

    public Long getDishId() {
        return dishId;
    }

    public Long getStallId() {
        return stallId;
    }

    public Integer getMealType() {
        return mealType;
    }

    public LocalDateTime getPickedAt() {
        return pickedAt;
    }

    public boolean isDrink() {
        return type != null && type.isDrink();
    }
}
