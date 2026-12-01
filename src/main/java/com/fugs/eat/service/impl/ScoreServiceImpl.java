package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.BayesianScore;
import com.fugs.eat.algorithm.TimeDecay;
import com.fugs.eat.dto.ReviewScoreDTO;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.ReviewMapper;
import com.fugs.eat.mapper.StallMapper;
import com.fugs.eat.service.ScoreService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 单菜品评分 = 时间衰减加权均分 → 贝叶斯平滑。
 * 课设数据量三位数，全量重算最简单且不会算错。
 */
@Service
public class ScoreServiceImpl implements ScoreService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private StallMapper stallMapper;

    @Value("${score.half-life-days:30}")
    private double halfLifeDays;

    @Value("${rank.prior-weight:10}")
    private int priorWeight;

    @Value("${rank.prior-score:3.50}")
    private BigDecimal priorScore;

    /**
     * 重算单个菜品评分（幂等）：读取有效评价 → 时间衰减加权均分 → 贝叶斯平滑 → 写回并刷新档口聚合。
     *
     * <p>采用全量重算而非增量累加，避免历史数据漂移；课设数据量下成本可接受。</p>
     *
     * <p>无评价时清空贝叶斯分，并把评价数、总分、均分一并清零；
     * 贝叶斯基线优先取同餐次均值，取不到才用配置的全局先验分。</p>
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void recalcDish(Long dishId) {
        if (dishId == null) {
            return;
        }
        Dish dish = dishMapper.selectById(dishId);
        if (dish == null) {
            return;
        }

        List<ReviewScoreDTO> rows = reviewMapper.selectScoresByDish(dishId);
        int cnt = rows.size();
        int sum = 0;
        double weightedSum = 0;
        double weightTotal = 0;
        LocalDateTime now = LocalDateTime.now();
        for (ReviewScoreDTO row : rows) {
            int score = row.getScoreOverall() == null ? 0 : row.getScoreOverall();
            double weight = TimeDecay.weight(row.getCreateTime(), now, halfLifeDays);
            sum += score;
            weightedSum += score * weight;
            weightTotal += weight;
        }

        BigDecimal avg = cnt == 0
                ? null
                : BigDecimal.valueOf(sum).divide(BigDecimal.valueOf(cnt), 2, RoundingMode.HALF_UP);

        BigDecimal bayes = null;
        if (cnt > 0) {
            double rWeighted = weightTotal > 0 ? weightedSum / weightTotal : 0;
            Double mealAvg = reviewMapper.selectMealTypeAvg(dish.getMealType());
            double baseline = mealAvg == null || mealAvg <= 0
                    ? priorScore.doubleValue()
                    : mealAvg;
            double value = BayesianScore.calc(weightTotal, rWeighted, baseline, priorWeight);
            bayes = BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP);
        }

        dishMapper.updateScore(dishId, sum, cnt, avg, bayes);
        stallMapper.refreshAggregate(dish.getStallId());
    }

    /**
     * 全量重建所有菜品评分（启动或定时任务使用），逐条复用 recalcDish，保证口径一致。
     *
     * @return 处理过的菜品数
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int recalcAll() {
        List<Dish> dishes = dishMapper.selectAllForScore();
        for (Dish dish : dishes) {
            recalcDish(dish.getId());
        }
        return dishes.size();
    }
}
