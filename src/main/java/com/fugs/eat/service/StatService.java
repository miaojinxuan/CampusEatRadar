package com.fugs.eat.service;

import com.fugs.eat.vo.CanteenStatVO;
import com.fugs.eat.vo.PickTopVO;
import com.fugs.eat.vo.ScoreDistVO;
import com.fugs.eat.vo.TrendVO;

import java.util.List;

/**
 * 统计图表与 Excel 导出服务接口。
 */
public interface StatService {

    List<CanteenStatVO> canteenAvg();

    List<TrendVO> trend();

    List<PickTopVO> pickTop(int limit);

    List<ScoreDistVO> scoreDist(Long dishId);
}
