package com.fugs.eat.vo;

import lombok.Data;

/**
 * 全校人格分布项，ratio 为百分比整数。
 */
@Data
public class TastePersonaDistVO {

    private String name;
    private int cnt;
    private int ratio;
}
