package com.fugs.eat.dto;

import lombok.Data;

import java.math.BigDecimal;

/**
 * 身体档案表单：只收原始身体数据，目标热量与宏量由服务端计算。
 */
@Data
public class NutritionProfileDTO {

    private Integer gender;
    private Integer birthYear;
    private Integer heightCm;
    private BigDecimal weightKg;
    private Integer activityLevel;
    private Integer goal;
}
