package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 口味邻居：相似度、共同喜欢的菜与公开标签。
 */
@Data
public class TasteNeighborVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long userId;
    private String nickname;
    private String personaName;
    /** 综合相似度 0~100。 */
    private int similarity;
    private List<String> commonDishes = new ArrayList<>();
    private List<String> publicTags = new ArrayList<>();
}
