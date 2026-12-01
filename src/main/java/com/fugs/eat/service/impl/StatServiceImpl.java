package com.fugs.eat.service.impl;

import com.fugs.eat.mapper.StatMapper;
import com.fugs.eat.service.StatService;
import com.fugs.eat.vo.CanteenStatVO;
import com.fugs.eat.vo.PickTopVO;
import com.fugs.eat.vo.ScoreDistVO;
import com.fugs.eat.vo.TrendVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 数据统计服务（只读），聚合结果由 SQL 计算，本类只做参数兜底。
 * 覆盖食堂评分、评分趋势、抽取排行、评分分布。
 */
@Service
public class StatServiceImpl implements StatService {

    private static final int PICK_TOP_DEFAULT = 10;
    private static final int PICK_TOP_MAX = 20;

    @Autowired
    private StatMapper statMapper;

    @Override
    public List<CanteenStatVO> canteenAvg() {
        return statMapper.selectCanteenAvg();
    }

    @Override
    public List<TrendVO> trend() {
        return statMapper.selectTrend();
    }

    /** 抽取排行：limit<=0 用默认 10，上限 20，防止拉取过多。 */
    @Override
    public List<PickTopVO> pickTop(int limit) {
        int safe = limit <= 0 ? PICK_TOP_DEFAULT : Math.min(limit, PICK_TOP_MAX);
        return statMapper.selectPickTop(safe);
    }

    @Override
    public List<ScoreDistVO> scoreDist(Long dishId) {
        return statMapper.selectScoreDist(dishId);
    }
}
