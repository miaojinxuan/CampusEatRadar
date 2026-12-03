package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 许愿池原始行：类型 3 且审核通过的漂流瓶。
 */
@Data
public class WishRowVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long id;
    private Long dishId;
    private String dishName;
    private Long stallId;
    private String stallName;
    private Long canteenId;
    private String canteenName;
    private Integer replyCnt;
}
