package com.fugs.eat.service;

/**
 * 评分重算。dish 的 5 个评分类字段只允许从这里写。
 * M4：时间衰减 + 贝叶斯平滑 + 同餐次基准分。
 */
public interface ScoreService {

    /**
     * 按有效评价（审核通过且未删除）全量重算单个菜品的分数。
     */
    void recalcDish(Long dishId);

    /**
     * 全站重算，返回处理的菜品数。
     */
    int recalcAll();
}
