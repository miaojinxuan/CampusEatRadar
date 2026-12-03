package com.fugs.eat.service.highlight;

import com.fugs.eat.algorithm.ComboKeyFunction;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.mapper.HighlightMapper;
import com.fugs.eat.vo.ComboItemVO;
import com.fugs.eat.vo.ComboRankVO;
import com.fugs.eat.vo.ComboSourceRowVO;
import com.fugs.eat.vo.DishBriefVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 一餐组合榜：把 pick_log.combo_ids 拆成稳定组合键后计数，出现两次以上才上榜。
 *
 * <p>组合拆分与排序由 {@link ComboKeyFunction} 完成；本类负责计数、过滤、
 * 补菜名与价格热量汇总。结果缓存默认 300 秒。</p>
 */
@Service
public class ComboRankService {

    private static final int MIN_COMBO_COUNT = 2;
    private static final int MAX_LIMIT = 50;

    private static final LocalCache<String, List<ComboRankVO>> CACHE = new LocalCache<>();

    @Autowired
    private HighlightMapper highlightMapper;

    @Value("${highlight.combo-rank.enabled:true}")
    private boolean enabled;

    @Value("${highlight.combo-rank.cache-seconds:300}")
    private long cacheSeconds;

    /** 全站组合榜；days 收敛到 7~365，limit 收敛到 1~50。 */
    public List<ComboRankVO> rank(int days, int limit) {
        if (!enabled) {
            return Collections.emptyList();
        }
        int safeDays = Math.min(Math.max(days, 7), 365);
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);
        String cacheKey = "hl:combo:" + safeDays + ":" + safeLimit;
        List<ComboRankVO> cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<ComboAccumulator> combos = aggregate(safeDays);
        if (combos.size() > safeLimit) {
            combos = combos.subList(0, safeLimit);
        }
        List<ComboRankVO> result = toVOs(combos);
        CACHE.put(cacheKey, result, ttlMillis());
        return result;
    }

    /** 详情页“最常搭配”：只保留包含当前菜品的组合。 */
    public List<ComboRankVO> ofDish(Long dishId, int limit) {
        if (!enabled || dishId == null || dishId <= 0) {
            return Collections.emptyList();
        }
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);
        String cacheKey = "hl:combo:dish:" + dishId + ":" + safeLimit;
        List<ComboRankVO> cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        List<ComboAccumulator> matched = new ArrayList<>();
        for (ComboAccumulator combo : aggregate(90)) {
            if (combo.ids.contains(dishId)) {
                matched.add(combo);
                if (matched.size() >= safeLimit) {
                    break;
                }
            }
        }
        List<ComboRankVO> result = toVOs(matched);
        CACHE.put(cacheKey, result, ttlMillis());
        return result;
    }

    /** 拆分、去重、计数并按出现次数降序；次数不足两次的组合直接丢弃。 */
    private List<ComboAccumulator> aggregate(int days) {
        Map<String, ComboAccumulator> byKey = new LinkedHashMap<>();
        for (ComboSourceRowVO row : highlightMapper.selectComboRows(days)) {
            List<Long> ids = ComboKeyFunction.normalize(row.getDishId(), row.getComboIds());
            // 只有一道菜的记录不构成“组合”，跳过
            if (ids.size() < 2) {
                continue;
            }
            String key = ComboKeyFunction.key(ids);
            ComboAccumulator combo = byKey.computeIfAbsent(key, k -> new ComboAccumulator(ids));
            combo.count++;
        }
        List<ComboAccumulator> combos = new ArrayList<>();
        for (ComboAccumulator combo : byKey.values()) {
            if (combo.count >= MIN_COMBO_COUNT) {
                combos.add(combo);
            }
        }
        combos.sort(Comparator
                .comparingInt((ComboAccumulator c) -> c.count).reversed()
                .thenComparing(c -> c.key));
        return combos;
    }

    /** 批量补菜名后组装 VO；价格与热量缺失按 0 处理，不阻断展示。 */
    private List<ComboRankVO> toVOs(List<ComboAccumulator> combos) {
        if (combos.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> allIds = new ArrayList<>();
        for (ComboAccumulator combo : combos) {
            allIds.addAll(combo.ids);
        }
        Map<Long, DishBriefVO> briefs = new HashMap<>();
        for (DishBriefVO brief : highlightMapper.selectDishBriefs(allIds)) {
            briefs.put(brief.getDishId(), brief);
        }

        List<ComboRankVO> result = new ArrayList<>(combos.size());
        for (ComboAccumulator combo : combos) {
            ComboRankVO vo = new ComboRankVO();
            vo.setComboKey(combo.key);
            vo.setCount(combo.count);
            vo.setAnchorDishId(combo.ids.get(0));

            List<ComboItemVO> items = new ArrayList<>(combo.ids.size());
            BigDecimal totalPrice = BigDecimal.ZERO;
            int totalKcal = 0;
            StringBuilder text = new StringBuilder();
            for (Long id : combo.ids) {
                DishBriefVO brief = briefs.get(id);
                if (brief == null) {
                    continue;
                }
                ComboItemVO item = new ComboItemVO();
                item.setDishId(brief.getDishId());
                item.setName(brief.getName());
                item.setPrice(brief.getPrice());
                item.setKcal(brief.getKcal());
                items.add(item);
                if (brief.getPrice() != null) {
                    totalPrice = totalPrice.add(brief.getPrice());
                }
                if (brief.getKcal() != null) {
                    totalKcal += brief.getKcal();
                }
                if (text.length() > 0) {
                    text.append(" + ");
                }
                text.append(brief.getName());
            }
            if (items.size() < 2) {
                continue;
            }
            vo.setItems(items);
            vo.setComboText(text.toString());
            vo.setTotalPrice(totalPrice);
            vo.setTotalKcal(totalKcal);
            result.add(vo);
        }
        return Collections.unmodifiableList(result);
    }

    private long ttlMillis() {
        return Math.max(cacheSeconds, 1L) * 1000L;
    }

    /** 组合累加器：ids 已排序去重，key 只算一次。 */
    private static final class ComboAccumulator {

        private final List<Long> ids;
        private final String key;
        private int count;

        private ComboAccumulator(List<Long> ids) {
            this.ids = ids;
            this.key = ComboKeyFunction.key(ids);
        }
    }
}
