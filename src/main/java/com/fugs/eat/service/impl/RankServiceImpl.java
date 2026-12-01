package com.fugs.eat.service.impl;

import com.fugs.eat.mapper.RankMapper;
import com.fugs.eat.service.RankService;
import com.fugs.eat.vo.RankItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 榜单服务。
 *
 * <p>只统计评价数达到 rank.min-reviews 的菜品，避免 1 条五星评价冲上榜首。
 * 排序类型走白名单归一（rating/hot/value），未知值回落到综合评分榜，
 * 防止前端参数被直接带入 SQL 排序。</p>
 */
@Service
public class RankServiceImpl implements RankService {

    @Autowired
    private RankMapper rankMapper;

    /** 上榜最少评价数，低于该值的菜品不参与排名。 */
    @Value("${rank.min-reviews:3}")
    private int minReviews;

    /** 查询榜单并回填名次；limit 收敛到 1-50，防止一次拉取过多。 */
    @Override
    public List<RankItemVO> rank(String type, int limit) {
        String safeType = normalize(type);
        int safeLimit = Math.min(Math.max(limit, 1), 50);
        List<RankItemVO> rows = rankMapper.selectRank(safeType, safeLimit, minReviews);
        for (int i = 0; i < rows.size(); i++) {
            rows.get(i).setRankNo(i + 1);
        }
        return rows;
    }

    /** 排序类型白名单：仅 hot/value 透传，其余一律回落到 rating。 */
    private String normalize(String type) {
        if ("hot".equals(type) || "value".equals(type)) {
            return type;
        }
        return "rating";
    }
}
