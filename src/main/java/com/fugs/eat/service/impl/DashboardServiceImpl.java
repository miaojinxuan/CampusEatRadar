package com.fugs.eat.service.impl;

import com.fugs.eat.mapper.BuddyPostMapper;
import com.fugs.eat.mapper.DishNutritionMapper;
import com.fugs.eat.mapper.FoodSpotMapper;
import com.fugs.eat.mapper.PickLogMapper;
import com.fugs.eat.mapper.ReviewAppealMapper;
import com.fugs.eat.mapper.ReviewMapper;
import com.fugs.eat.mapper.ReviewReportMapper;
import com.fugs.eat.mapper.TagMapper;
import com.fugs.eat.service.DashboardService;
import com.fugs.eat.vo.DashboardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 后台首页 KPI 聚合服务，只读统计。
 * <p>
 * 汇总待审核评价/举报/申诉/投稿数与今日抽取次数，供工作台角标展示。
 * 依赖表：review、review_report、review_appeal、pick_log、food_spot。
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private ReviewReportMapper reviewReportMapper;

    @Autowired
    private ReviewAppealMapper reviewAppealMapper;

    @Autowired
    private PickLogMapper pickLogMapper;

    @Autowired
    private FoodSpotMapper foodSpotMapper;

    @Autowired
    private DishNutritionMapper dishNutritionMapper;

    @Autowired
    private BuddyPostMapper buddyPostMapper;

    @Autowired
    private TagMapper tagMapper;

    /**
     * 读取各待办计数与今日抽取数；均为实时 count，无缓存。
     */
    @Override
    public DashboardVO kpi() {
        DashboardVO vo = new DashboardVO();
        vo.setPendingReview(reviewMapper.countPending());
        vo.setPendingReport(reviewReportMapper.countPending());
        vo.setPendingAppeal(reviewAppealMapper.countPending());
        vo.setPendingSpot(foodSpotMapper.countPending());
        vo.setTodayPicks(pickLogMapper.countToday());
        // 覆盖率缺失数 = 在售菜品 - 已录入营养，实时 count 即可
        vo.setNutritionMissing(Math.max(
                dishNutritionMapper.countActiveDishes() - dishNutritionMapper.countCovered(), 0));
        // M13：待审搭子与待审标签，侧边栏红点
        vo.setPendingBuddy(buddyPostMapper.countPending());
        vo.setPendingTag(tagMapper.countPending());
        return vo;
    }
}
