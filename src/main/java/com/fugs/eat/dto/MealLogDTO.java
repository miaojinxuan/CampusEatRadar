package com.fugs.eat.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 记一餐入参：菜品 + 餐次 + 份数 + 幂等键。
 * 日期由服务端取当天，不接受客户端回填，避免补记历史。
 */
@Data
public class MealLogDTO {

    private Long dishId;
    private Integer mealType;
    private BigDecimal servings;
    private String clientId;
}
