package com.fugs.eat.entity;

import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 用户记餐。
 * 营养字段为写入时快照（已乘份数），后台修改菜品营养不追溯历史；
 * uk(user_id, client_id) 负责重复提交幂等。
 */
@Data
public class MealLog {

    private Long id;
    private Long userId;
    private LocalDate logDate;
    private Integer mealType;
    private Long dishId;
    private Long spotId;
    private String nameSnapshot;
    private BigDecimal servings;
    private Integer caloriesKcal;
    private BigDecimal proteinG;
    private BigDecimal fatG;
    private BigDecimal carbsG;
    private String clientId;
    private LocalDateTime createTime;
}
