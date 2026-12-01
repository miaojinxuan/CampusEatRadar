package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 后台营养覆盖率。
 */
@Data
public class NutritionCoverageVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private int total;
    private int covered;
    private int missing;
    private int percent;
}
