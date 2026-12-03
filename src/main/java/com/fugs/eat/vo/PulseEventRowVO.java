package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 校园食潮聚合行：某菜品在某类行为下的次数与平均时间差。
 * 时间差以小时计，交给纯函数做指数衰减。
 */
@Data
public class PulseEventRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    /** 1 摇中 2 吃过 3 记餐 4 有效评价 5 收藏 6 不喜欢。 */
    private Integer eventType;
    private Integer cnt;
    private Double avgHours;
}
