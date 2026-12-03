package com.fugs.eat.service.highlight;

import com.fugs.eat.algorithm.WishAggregationFunction;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.mapper.HighlightMapper;
import com.fugs.eat.vo.WishBoardVO;
import com.fugs.eat.vo.WishCountVO;
import com.fugs.eat.vo.WishRowVO;
import com.fugs.eat.vo.WishTagRowVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 许愿池榜单：把 type=3 且审核通过的漂流瓶聚合为菜品 / 档口 / 食堂 / 标签榜。
 *
 * <p>商家范围只统计当前档口；管理员只看聚合，不返回用户身份。
 * 结果缓存 5 分钟。</p>
 */
@Service
public class WishBoardService {

    private static final int TOP_LIMIT = 10;

    private static final LocalCache<String, WishBoardVO> CACHE = new LocalCache<>();

    @Autowired
    private HighlightMapper highlightMapper;

    @Value("${highlight.wish-board.enabled:true}")
    private boolean enabled;

    @Value("${highlight.wish-board.cache-seconds:300}")
    private long cacheSeconds;

    /**
     * @param scope   portal / merchant / admin
     * @param stallId 商家范围必填，其他范围传 null
     */
    public WishBoardVO board(String scope, Long stallId, int days) {
        String safeScope = normalizeScope(scope);
        if (!enabled) {
            return WishBoardVO.empty(safeScope);
        }
        int safeDays = Math.min(Math.max(days, 1), 90);
        Long filterStall = "merchant".equals(safeScope) ? stallId : null;
        if ("merchant".equals(safeScope) && filterStall == null) {
            return WishBoardVO.empty(safeScope);
        }
        String cacheKey = "hl:wish:" + safeScope + ":" + filterStall + ":" + safeDays;
        WishBoardVO cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<WishRowVO> rows = highlightMapper.selectWishRows(safeDays, filterStall);
        WishBoardVO vo = WishBoardVO.empty(safeScope);
        if (rows == null || rows.isEmpty()) {
            CACHE.put(cacheKey, vo, ttlMillis());
            return vo;
        }
        vo.setTotal(rows.size());

        Map<Long, WishCountVO> dishMap = new LinkedHashMap<>();
        Map<Long, WishCountVO> stallMap = new LinkedHashMap<>();
        Map<Long, WishCountVO> canteenMap = new LinkedHashMap<>();
        List<Long> bottleIds = new ArrayList<>(rows.size());

        for (WishRowVO row : rows) {
            bottleIds.add(row.getId());
            if (row.getDishId() != null) {
                WishCountVO dish = dishMap.computeIfAbsent(row.getDishId(), k -> {
                    WishCountVO item = new WishCountVO();
                    item.setId(row.getDishId());
                    item.setName(row.getDishName() == null ? "未命名菜品" : row.getDishName());
                    item.setExtra(location(row.getCanteenName(), row.getStallName()));
                    return item;
                });
                dish.setCount(dish.getCount() + 1);
            }
            if (row.getStallId() != null) {
                WishCountVO stall = stallMap.computeIfAbsent(row.getStallId(), k -> {
                    WishCountVO item = new WishCountVO();
                    item.setId(row.getStallId());
                    item.setName(row.getStallName() == null ? "未命名档口" : row.getStallName());
                    item.setExtra(row.getCanteenName());
                    return item;
                });
                stall.setCount(stall.getCount() + 1);
            }
            if (row.getCanteenId() != null) {
                WishCountVO canteen = canteenMap.computeIfAbsent(row.getCanteenId(), k -> {
                    WishCountVO item = new WishCountVO();
                    item.setId(row.getCanteenId());
                    item.setName(row.getCanteenName() == null ? "未命名食堂" : row.getCanteenName());
                    return item;
                });
                canteen.setCount(canteen.getCount() + 1);
            }
        }

        vo.setDishes(toTopCounts(dishMap));
        vo.setStalls(toTopCounts(stallMap));
        vo.setCanteens(toTopCounts(canteenMap));

        List<WishTagRowVO> tagRows = highlightMapper.selectWishTags(bottleIds);
        if (tagRows != null && !tagRows.isEmpty()) {
            List<String> names = new ArrayList<>(tagRows.size());
            for (WishTagRowVO row : tagRows) {
                names.add(row.getName());
            }
            Map<String, Integer> tagCounts = WishAggregationFunction.countNames(names);
            List<WishCountVO> tags = new ArrayList<>();
            for (Map.Entry<String, Integer> entry
                    : WishAggregationFunction.top(tagCounts, TOP_LIMIT)) {
                WishCountVO item = new WishCountVO();
                item.setName(entry.getKey());
                item.setCount(entry.getValue());
                tags.add(item);
            }
            vo.setTags(tags);
        }

        CACHE.put(cacheKey, vo, ttlMillis());
        return vo;
    }

    private List<WishCountVO> toTopCounts(Map<Long, WishCountVO> map) {
        List<WishCountVO> items = new ArrayList<>(map.values());
        items.sort(java.util.Comparator
                .comparingInt(WishCountVO::getCount).reversed()
                .thenComparing(item -> item.getName() == null ? "" : item.getName()));
        if (items.size() > TOP_LIMIT) {
            return new ArrayList<>(items.subList(0, TOP_LIMIT));
        }
        return items;
    }

    private String location(String canteen, String stall) {
        if (canteen == null && stall == null) {
            return null;
        }
        if (canteen == null) {
            return stall;
        }
        if (stall == null) {
            return canteen;
        }
        return canteen + " · " + stall;
    }

    private String normalizeScope(String scope) {
        if ("merchant".equals(scope) || "admin".equals(scope)) {
            return scope;
        }
        return "portal";
    }

    private long ttlMillis() {
        return Math.max(cacheSeconds, 1L) * 1000L;
    }
}
