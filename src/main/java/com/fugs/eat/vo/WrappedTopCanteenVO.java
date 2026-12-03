package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;

/**
 * 干饭 Wrapped 最常去食堂。
 */
@Data
public class WrappedTopCanteenVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String canteenName;
    private Integer count;
}
