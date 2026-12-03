package com.fugs.eat.vo;

import lombok.Data;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 许愿池榜单：总愿望数与菜品、档口、食堂、标签聚合。
 */
@Data
public class WishBoardVO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String scope;
    private int total;
    private List<WishCountVO> dishes = new ArrayList<>();
    private List<WishCountVO> stalls = new ArrayList<>();
    private List<WishCountVO> canteens = new ArrayList<>();
    private List<WishCountVO> tags = new ArrayList<>();

    public static WishBoardVO empty(String scope) {
        WishBoardVO vo = new WishBoardVO();
        vo.setScope(scope);
        return vo;
    }
}
