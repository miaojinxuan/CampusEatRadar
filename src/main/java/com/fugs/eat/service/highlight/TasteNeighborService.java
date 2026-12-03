package com.fugs.eat.service.highlight;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fugs.eat.algorithm.TasteSimilarityFunction;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.entity.UserTasteProfile;
import com.fugs.eat.mapper.HighlightMapper;
import com.fugs.eat.mapper.UserTasteProfileMapper;
import com.fugs.eat.vo.TasteNeighborRowVO;
import com.fugs.eat.vo.TasteNeighborVO;
import com.fugs.eat.vo.UserDishRowVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 口味邻居：读取公开画像，按六维雷达余弦与 Top 标签 Jaccard 排序，取 Top N。
 *
 * <p>只统计 hidden=0 且 confidence&gt;=1 的画像；不返回隐私字段。
 * 相似度全部委托 {@link TasteSimilarityFunction}，结果缓存 10 分钟。</p>
 */
@Service
public class TasteNeighborService {

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final int CANDIDATE_LIMIT = 50;
    private static final int MAX_LIMIT = 5;
    private static final int COMMON_DISH_LIMIT = 3;

    private static final LocalCache<String, List<TasteNeighborVO>> CACHE = new LocalCache<>();

    @Autowired
    private HighlightMapper highlightMapper;

    @Autowired
    private UserTasteProfileMapper tasteProfileMapper;

    @Value("${highlight.taste-neighbors.enabled:true}")
    private boolean enabled;

    @Value("${highlight.taste-neighbors.cache-seconds:600}")
    private long cacheSeconds;

    /** 为当前用户计算口味邻居；样本不足或画像缺失时返回空列表。 */
    public List<TasteNeighborVO> neighbors(Long userId, int limit) {
        if (!enabled || userId == null) {
            return Collections.emptyList();
        }
        int safeLimit = Math.min(Math.max(limit, 1), MAX_LIMIT);
        String cacheKey = "hl:neighbors:" + userId + ":" + safeLimit;
        List<TasteNeighborVO> cached = CACHE.get(cacheKey);
        if (cached != null) {
            return cached;
        }

        UserTasteProfile me = tasteProfileMapper.selectByUserId(userId);
        if (me == null) {
            return Collections.emptyList();
        }
        int[] myRadar = parseRadar(me.getRadar());
        List<String> myTags = parseTags(me.getTopTags());
        if (myRadar.length == 0 && myTags.isEmpty()) {
            return Collections.emptyList();
        }

        List<TasteNeighborRowVO> candidates =
                highlightMapper.selectPublicTasteProfiles(userId, CANDIDATE_LIMIT);
        if (candidates == null || candidates.isEmpty()) {
            return Collections.emptyList();
        }

        List<Long> userIds = new ArrayList<>(candidates.size() + 1);
        userIds.add(userId);
        for (TasteNeighborRowVO candidate : candidates) {
            userIds.add(candidate.getUserId());
        }
        Map<Long, Set<Long>> userDishIds = new HashMap<>();
        Map<Long, String> dishNames = new HashMap<>();
        for (UserDishRowVO row : highlightMapper.selectUserDishNames(userIds)) {
            userDishIds.computeIfAbsent(row.getUserId(), k -> new LinkedHashSet<>())
                    .add(row.getDishId());
            if (row.getName() != null) {
                dishNames.put(row.getDishId(), row.getName());
            }
        }

        List<Scored> scored = new ArrayList<>(candidates.size());
        for (TasteNeighborRowVO candidate : candidates) {
            int[] radar = parseRadar(candidate.getRadar());
            List<String> tags = parseTags(candidate.getTopTags());
            double cosine = TasteSimilarityFunction.cosine(myRadar, radar);
            double jaccard = TasteSimilarityFunction.jaccard(myTags, tags);
            double combined = TasteSimilarityFunction.combined(cosine, jaccard);
            if (combined > 0) {
                scored.add(new Scored(candidate, tags, combined));
            }
        }
        if (scored.isEmpty()) {
            List<TasteNeighborVO> empty = Collections.emptyList();
            CACHE.put(cacheKey, empty, ttlMillis());
            return empty;
        }
        scored.sort(Comparator.comparingDouble((Scored s) -> s.similarity).reversed()
                .thenComparing(s -> s.row.getUserId()));
        if (scored.size() > safeLimit) {
            scored = scored.subList(0, safeLimit);
        }

        Set<Long> myDishes = userDishIds.getOrDefault(userId, Collections.emptySet());
        List<TasteNeighborVO> result = new ArrayList<>(scored.size());
        for (Scored item : scored) {
            TasteNeighborVO vo = new TasteNeighborVO();
            vo.setUserId(item.row.getUserId());
            vo.setNickname(isBlank(item.row.getNickname()) ? "匿名同学" : item.row.getNickname());
            vo.setPersonaName(item.row.getPersonaName());
            vo.setSimilarity(TasteSimilarityFunction.percent(item.similarity));

            Set<Long> common = new LinkedHashSet<>(myDishes);
            common.retainAll(userDishIds.getOrDefault(item.row.getUserId(), Collections.emptySet()));
            List<String> names = new ArrayList<>();
            for (Long dishId : common) {
                String name = dishNames.get(dishId);
                if (name != null) {
                    names.add(name);
                }
                if (names.size() >= COMMON_DISH_LIMIT) {
                    break;
                }
            }
            vo.setCommonDishes(names);
            vo.setPublicTags(item.tags.size() > 6 ? item.tags.subList(0, 6) : item.tags);
            result.add(vo);
        }

        List<TasteNeighborVO> finalResult = Collections.unmodifiableList(result);
        CACHE.put(cacheKey, finalResult, ttlMillis());
        return finalResult;
    }

    private int[] parseRadar(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new int[0];
        }
        try {
            return JSON.readValue(json, int[].class);
        } catch (Exception e) {
            return new int[0];
        }
    }

    private List<String> parseTags(String json) {
        if (json == null || json.trim().isEmpty()) {
            return Collections.emptyList();
        }
        try {
            String[] values = JSON.readValue(json, String[].class);
            List<String> tags = new ArrayList<>(values.length);
            for (String value : values) {
                if (!isBlank(value)) {
                    tags.add(value);
                }
            }
            return tags;
        } catch (Exception e) {
            return Collections.emptyList();
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }

    private long ttlMillis() {
        return Math.max(cacheSeconds, 1L) * 1000L;
    }

    private static final class Scored {

        private final TasteNeighborRowVO row;
        private final List<String> tags;
        private final double similarity;

        private Scored(TasteNeighborRowVO row, List<String> tags, double similarity) {
            this.row = row;
            this.tags = tags;
            this.similarity = similarity;
        }
    }
}
