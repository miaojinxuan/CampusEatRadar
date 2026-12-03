package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * 三张卡候选菜品：在摇一摇候选投影上补充辣度、热量与蛋白质，
 * 供纯函数计算“稳稳的幸福 / 今天尝鲜 / 轻负担”。
 */
@Data
public class ThreeCardCandidateVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long dishId;
    private String name;
    private BigDecimal price;
    private String imageUrl;
    private BigDecimal bayesScore;
    private Integer scoreCnt;
    private Integer pickCnt;
    private Integer spicyLevel;
    private Integer kcal;
    private BigDecimal protein;
    private String stallName;
    private Integer floorNo;
    private String canteenName;
    private Long canteenId;
    private Long stallId;
    private String dishRole;
}
