package com.fugs.eat.vo;

import lombok.Data;

/**
 * 画像趣味标签展示项。
 */
@Data
public class TasteTagVO {

    private Long id;
    private String name;
    /** 是否为当前人格主标签 */
    private boolean main;
}
