package com.fugs.eat.service.highlight;

import com.fugs.eat.algorithm.PulseScoreFunction;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.mapper.HighlightMapper;
import com.fugs.eat.vo.DishBriefVO;
import com.fugs.eat.vo.FoodPulseItemVO;
import com.fugs.eat.vo.PulseEventRowVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 校园食潮：把近 24 小时与近 7 天的行为聚合成“此刻食堂”热度榜。
 *
 * <p>权重与衰减全部委托 {@link PulseScoreFunction}；本类只负责取数、合并、
 * 按热度排序与补菜名。结果缓存默认 60 秒，避免首页每次刷新都打数据库。</p>
 */
@Service
public class FoodPulseService {

    private static final String CACHE_KEY = "hl:pulse";
    private static final int TOP_LIMIT = 5;

    private static final LocalCache<String, List<FoodPulseItemVO>> CACHE = new LocalCache<>();

    @Autowired
    private HighlightMapper highlightMapper;

    @Value("${highlight.food-pulse.enabled:true}")
    private boolean enabled;

    @Value("${highlight.food-pulse.cache-seconds:60}")
    private long cacheSeconds;

    /** 首页食潮卡片；无数据或功能关闭时返回空列表，由前端展示空态。 */
    public List<FoodPulseItemVO> pulse() {
        if (!enabled) {
            return Collections.emptyList();
        }
        List<FoodPulseItemVO> cached = CACHE.get(CACHE_KEY);
        if (cached != null) {
            return cached;
        }

        Map<Long, Double> heatMap = new HashMap<>();
        for (PulseEventRowVO row : highlightMapper.selectPulseEvents()) {
            if (row.getDishId() == null) {
                continue;
            }
            int count = row.getCnt() == null ? 0 : row.getCnt();
            double avgHours = row.getAvgHours() == null ? 0.0 : row.getAvgHours();
            double heat = PulseScoreFunction.eventHeat(row.getEventType(), count, avgHours);
            if (heat > 0) {
                heatMap.merge(row.getDishId(), heat, Double::sum);
            }
        }
        if (heatMap.isEmpty()) {
            List<FoodPulseItemVO> empty = Collections.emptyList();
            CACHE.put(CACHE_KEY, empty, ttlMillis());
            return empty;
        }

        List<Map.Entry<Long, Double>> ranked = new ArrayList<>(heatMap.entrySet());
        ranked.sort(Map.Entry.<Long, Double>comparingByValue(Comparator.reverseOrder()));
        if (ranked.size() > TOP_LIMIT) {
            ranked = ranked.subList(0, TOP_LIMIT);
        }

        List<Long> ids = new ArrayList<>(ranked.size());
        for (Map.Entry<Long, Double> entry : ranked) {
            ids.add(entry.getKey());
        }
        Map<Long, DishBriefVO> briefs = loadBriefs(ids);

        double maxHeat = ranked.get(0).getValue();
        List<FoodPulseItemVO> items = new ArrayList<>(ranked.size());
        for (Map.Entry<Long, Double> entry : ranked) {
            DishBriefVO brief = briefs.get(entry.getKey());
            if (brief == null) {
                continue;
            }
            FoodPulseItemVO item = new FoodPulseItemVO();
            item.setDishId(brief.getDishId());
            item.setName(brief.getName());
            item.setStallName(brief.getStallName());
            item.setPrice(brief.getPrice());
            item.setImageUrl(brief.getImageUrl());
            item.setHeat(round(entry.getValue()));
            item.setScore(PulseScoreFunction.toScore(entry.getValue(), maxHeat));
            items.add(item);
        }

        List<FoodPulseItemVO> result = items.isEmpty()
                ? Collections.emptyList() : Collections.unmodifiableList(items);
        CACHE.put(CACHE_KEY, result, ttlMillis());
        return result;
    }

    private Map<Long, DishBriefVO> loadBriefs(List<Long> ids) {
        Map<Long, DishBriefVO> map = new HashMap<>();
        if (ids.isEmpty()) {
            return map;
        }
        for (DishBriefVO brief : highlightMapper.selectDishBriefs(ids)) {
            map.put(brief.getDishId(), brief);
        }
        return map;
    }

    private double round(double value) {
        return BigDecimal.valueOf(value).setScale(2, RoundingMode.HALF_UP).doubleValue();
    }

    private long ttlMillis() {
        return Math.max(cacheSeconds, 1L) * 1000L;
    }
}
