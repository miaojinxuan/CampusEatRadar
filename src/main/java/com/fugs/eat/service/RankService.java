package com.fugs.eat.service;

import com.fugs.eat.vo.RankItemVO;

import java.util.List;

public interface RankService {

    /**
     * @param type  rating / hot / value，非法值按 rating 处理
     * @param limit 返回条数
     */
    List<RankItemVO> rank(String type, int limit);
}
