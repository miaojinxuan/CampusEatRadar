package com.fugs.eat.service.impl;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fugs.eat.algorithm.TagNormalizer;
import com.fugs.eat.algorithm.TastePersonaClassifier;
import com.fugs.eat.algorithm.TasteRadarCalculator;
import com.fugs.eat.algorithm.TasteWeight;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.TasteAggregateDTO;
import com.fugs.eat.dto.TasteEventDTO;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.entity.Tag;
import com.fugs.eat.entity.UserTasteProfile;
import com.fugs.eat.mapper.SysUserMapper;
import com.fugs.eat.mapper.TagMapper;
import com.fugs.eat.mapper.TagRelMapper;
import com.fugs.eat.mapper.UserTasteProfileMapper;
import com.fugs.eat.service.TagService;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.vo.TastePersonaDistVO;
import com.fugs.eat.vo.TasteProfileVO;
import com.fugs.eat.vo.TasteTagVO;
import com.fugs.eat.vo.TagVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * M14 干饭画像服务。
 * <p>
 * 只读 review / favorite / meal_log / pick_log / buddy_* 与 tag_rel：
 * 五类行为按 5/4/3/3/2/1.5 权重、90 天半衰期聚合，产出人格、六维雷达与趣味标签快照。
 * 趣味标签写入 tag_rel(target_type=5)，不参与菜品/饭搭子标签选择。
 */
@Service
public class TasteProfileServiceImpl implements TasteProfileService {

    private static final Logger log = LoggerFactory.getLogger(TasteProfileServiceImpl.class);

    private static final int WINDOW_DAYS = 180;
    private static final int BATCH_SIZE = 200;
    private static final int MAX_BATCH_ROUNDS = 100;
    private static final long DAY_MILLIS = 24L * 60 * 60 * 1000;
    private static final long DIRTY_MIN_GAP_MINUTES = 5;

    private static final ObjectMapper JSON = new ObjectMapper();
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final LocalCache<String, Integer> refreshCache = new LocalCache<>();
    private final ConcurrentHashMap<Long, Long> dirtyUsers = new ConcurrentHashMap<>();

    @Autowired
    private UserTasteProfileMapper profileMapper;

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private TagRelMapper tagRelMapper;

    @Autowired
    private TagService tagService;

    @Override
    public TasteProfileVO getProfile(Long targetId, Long viewerId) {
        if (targetId == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        SysUser user = userMapper.selectById(targetId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        UserTasteProfile profile = profileMapper.selectByUserId(targetId);
        if (profile == null) {
            profile = recompute(targetId);
        }
        if (profile == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "画像暂不可用");
        }
        boolean self = viewerId != null && viewerId.equals(targetId);
        TasteProfileVO vo = buildVo(user, profile, self);
        boolean hidden = profile.getHidden() != null && profile.getHidden() == 1;
        if (hidden && !self) {
            hideDetail(vo);
            // 校园人格分布不是个人明细，隐藏画像时仍展示
            vo.setDistribution(distribution(5));
        } else {
            vo.setDistribution(distribution(5));
        }
        return vo;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TasteProfileVO refresh(Long userId) {
        if (userId == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        int used = refreshCache.increment("taste:refresh:" + userId, DAY_MILLIS);
        if (used > 1) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天已经重新生成过画像，明天再来");
        }
        recompute(userId);
        return getProfile(userId, userId);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateHidden(Long userId, int hidden) {
        if (hidden != 0 && hidden != 1) {
            throw new BusinessException("请选择公开或隐藏");
        }
        if (profileMapper.selectByUserId(userId) == null) {
            recompute(userId);
        }
        profileMapper.updateHidden(userId, hidden);
    }

    @Override
    public void markDirty(Long userId) {
        if (userId != null) {
            dirtyUsers.put(userId, System.currentTimeMillis());
        }
    }

    /**
     * 重算脏用户。距上次计算不足 5 分钟的直接跳过，保证同一用户 5 分钟最多重算一次。
     */
    @Override
    public int flushDirty() {
        int done = 0;
        for (Long userId : new ArrayList<>(dirtyUsers.keySet())) {
            dirtyUsers.remove(userId);
            UserTasteProfile existing = profileMapper.selectByUserId(userId);
            if (existing != null && existing.getComputedAt() != null
                    && existing.getComputedAt().isAfter(LocalDateTime.now().minusMinutes(DIRTY_MIN_GAP_MINUTES))) {
                continue;
            }
            try {
                recompute(userId);
                done++;
            } catch (Exception e) {
                log.warn("画像脏重算失败 userId={}", userId, e);
            }
        }
        return done;
    }

    /**
     * 全量重算近 180 天有行为的用户，每批 200，避免一次拉起过多连接。
     */
    @Override
    public int recalcAll() {
        LocalDateTime since = LocalDateTime.now().minusDays(WINDOW_DAYS);
        int offset = 0;
        int done = 0;
        for (int round = 0; round < MAX_BATCH_ROUNDS; round++) {
            List<Long> ids = profileMapper.selectActiveUserIds(since, offset, BATCH_SIZE);
            if (ids == null || ids.isEmpty()) {
                break;
            }
            for (Long userId : ids) {
                try {
                    recompute(userId);
                    done++;
                } catch (Exception e) {
                    log.warn("画像全量重算失败 userId={}", userId, e);
                }
            }
            offset += ids.size();
        }
        return done;
    }

    @Override
    public List<TastePersonaDistVO> distribution(int limit) {
        int safeLimit = Math.min(Math.max(limit, 1), 8);
        List<String> names = new ArrayList<>(TastePersonaClassifier.PERSONA_TAG_NAMES);
        List<TastePersonaDistVO> list = profileMapper.selectPersonaDistribution(names, safeLimit);
        int total = profileMapper.countVisiblePersonaUsers();
        for (TastePersonaDistVO item : list) {
            item.setRatio(total > 0 ? Math.round(item.getCnt() * 100f / total) : 0);
        }
        return list == null ? new ArrayList<>() : list;
    }

    /**
     * 聚合 + 人格 + 雷达 + 趣味标签，并写入快照。返回落库后的最新快照。
     */
    @Transactional(rollbackFor = Exception.class)
    public UserTasteProfile recompute(Long userId) {
        TasteAggregateDTO agg = aggregate(userId);
        TastePersonaClassifier.Persona persona = TastePersonaClassifier.classify(agg);
        int[] radar = TasteRadarCalculator.calculate(agg);
        agg.setRadar(radar);
        agg.setHealthScore(radar[TasteRadarCalculator.DIM_HEALTH]);
        List<String> funTags = TastePersonaClassifier.selectFunTags(agg, persona);
        Long personaTagId = syncFunTags(userId, funTags, persona.getTag());

        UserTasteProfile profile = new UserTasteProfile();
        profile.setUserId(userId);
        profile.setDataCount(agg.getDataCount());
        profile.setConfidence(TasteWeight.confidence(agg.getDataCount()));
        profile.setPersonaCode(agg.getDataCount() < 5 ? null : persona.getCode());
        profile.setPersonaName(agg.getDataCount() < 5 ? null : persona.getName());
        profile.setPersonaTagId(agg.getDataCount() < 5 ? null : personaTagId);
        profile.setSpicyAvg(decimal(agg.getSpicyAvg(), 2));
        profile.setPriceAvg(decimal(agg.getPriceAvg(), 2));
        profile.setKcalAvg(agg.getKcalAvg() == null ? null : (int) Math.round(agg.getKcalAvg()));
        profile.setHealthScore(agg.getHealthScore());
        profile.setMeatRatio(decimal(agg.getMeatRatio(), 3));
        profile.setNightRatio(decimal(agg.getNightRatio(), 3));
        profile.setNovelty(decimal(agg.getNovelty(), 3));
        profile.setRadar(toJsonRadar(radar));
        profile.setTopTags(toJsonStringArray(agg.getTopTags()));
        profile.setCanteenTop(toJsonStringArray(agg.getCanteenTop()));
        profile.setMealTime(toJsonIntMap(agg.getMealTime()));
        profile.setComputedAt(LocalDateTime.now());
        profileMapper.upsert(profile);
        return profileMapper.selectByUserId(userId);
    }

    // ==================== 聚合 ====================

    private TasteAggregateDTO aggregate(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        List<TasteEventDTO> events = profileMapper.selectEvents(userId, now.minusDays(WINDOW_DAYS));
        TasteAggregateDTO agg = new TasteAggregateDTO();
        if (events == null || events.isEmpty()) {
            agg.setMealTime(emptyMealTime());
            return agg;
        }
        agg.setDataCount(events.size());

        double totalW = 0;
        double spicyW = 0;
        double priceW = 0;
        double kcalW = 0;
        double meatW = 0;
        double proteinW = 0;
        double lightW = 0;
        double dietW = 0;
        double carbW = 0;
        double sweetW = 0;
        double sourW = 0;

        int night = 0;
        int breakfast = 0;
        int lunch = 0;
        int dinner = 0;
        int offPeak = 0;
        int highPrice = 0;
        int pickEaten = 0;

        Set<Long> dishIds = new HashSet<>();
        Set<String> canteens = new HashSet<>();
        Map<String, Double> canteenWeights = new LinkedHashMap<>();
        Map<String, Double> tagScores = new LinkedHashMap<>();
        Map<String, Integer> mealTime = emptyMealTime();

        for (TasteEventDTO event : events) {
            long days = event.getEventTime() == null ? 0
                    : ChronoUnit.DAYS.between(event.getEventTime(), now);
            double w = TasteWeight.decay(event.getBaseWeight() == null ? 1.0
                    : event.getBaseWeight().doubleValue(), days);
            totalW += w;

            if (event.getDishId() != null) {
                dishIds.add(event.getDishId());
            }
            if (event.getSpicyLevel() != null) {
                spicyW += w * event.getSpicyLevel();
            }
            if (event.getPrice() != null) {
                double price = event.getPrice().doubleValue();
                priceW += w * price;
                if (price >= 25) {
                    highPrice++;
                }
            }
            if (event.getKcal() != null) {
                kcalW += w * event.getKcal();
            }
            if (event.getMeatType() != null) {
                meatW += w * meatValue(event.getMeatType());
                if (event.getMeatType() == 3) {
                    proteinW += w;
                }
            }
            if (event.getCanteenName() != null && !event.getCanteenName().isEmpty()) {
                canteens.add(event.getCanteenName());
                canteenWeights.merge(event.getCanteenName(), w, Double::sum);
            }

            Set<String> names = tagNames(event);
            if (containsAny(names, "清淡", "减脂", "轻食")) {
                lightW += w;
            }
            if (containsAny(names, "减脂")) {
                dietW += w;
            }
            if (containsAny(names, "面食控", "米饭党", "碳水")) {
                carbW += w;
            }
            if (containsAny(names, "甜")) {
                sweetW += w;
            }
            if (containsAny(names, "酸甜")) {
                sourW += w;
            }
            for (String name : names) {
                tagScores.merge(name, w, Double::sum);
            }

            if ("pick_eaten".equals(event.getEventType())) {
                pickEaten++;
            }

            int hour = event.getEventTime() == null ? 12 : event.getEventTime().getHour();
            if (hour >= 21 || hour < 5) {
                night++;
                mealTime.merge("夜宵", 1, Integer::sum);
            } else if (hour < 10) {
                breakfast++;
                mealTime.merge("早餐", 1, Integer::sum);
            } else if (hour < 15) {
                lunch++;
                mealTime.merge("午餐", 1, Integer::sum);
            } else {
                dinner++;
                mealTime.merge("晚餐", 1, Integer::sum);
            }
            boolean lunchPeak = hour == 11 || hour == 12 || hour == 13;
            boolean dinnerPeak = hour == 17 || hour == 18 || hour == 19;
            if (!lunchPeak && !dinnerPeak) {
                offPeak++;
            }
        }

        int count = events.size();
        agg.setTotalWeight(totalW);
        agg.setSpicyAvg(totalW > 0 ? spicyW / totalW : null);
        agg.setPriceAvg(totalW > 0 ? priceW / totalW : null);
        agg.setKcalAvg(kcalW > 0 ? kcalW / totalW : null);
        agg.setMeatRatio(totalW > 0 ? meatW / totalW : 0);
        agg.setProteinRatio(totalW > 0 ? proteinW / totalW : 0);
        agg.setLightTagRatio(totalW > 0 ? lightW / totalW : 0);
        agg.setDietTagRatio(totalW > 0 ? dietW / totalW : 0);
        agg.setCarbTagRatio(totalW > 0 ? carbW / totalW : 0);
        agg.setSweetTagRatio(totalW > 0 ? sweetW / totalW : 0);
        agg.setSourSweetTagRatio(totalW > 0 ? sourW / totalW : 0);
        agg.setNightRatio(count > 0 ? (double) night / count : 0);
        agg.setBreakfastRatio(count > 0 ? (double) breakfast / count : 0);
        agg.setLunchRatio(count > 0 ? (double) lunch / count : 0);
        agg.setDinnerRatio(count > 0 ? (double) dinner / count : 0);
        agg.setOffPeakRatio(count > 0 ? (double) offPeak / count : 0);
        agg.setHighPriceRatio(count > 0 ? (double) highPrice / count : 0);
        agg.setDistinctDishCount(dishIds.size());
        agg.setDistinctCanteenCount(canteens.size());
        agg.setPickEatenCount(pickEaten);
        agg.setNovelty(count > 0 ? (double) dishIds.size() / count : 0);
        agg.setMealTime(mealTime);
        agg.setTagScores(tagScores);
        agg.setTopTags(topTags(tagScores, 6));
        agg.setCanteenTop(topCanteens(canteenWeights, 3));
        return agg;
    }

    private Set<String> tagNames(TasteEventDTO event) {
        Set<String> names = new LinkedHashSet<>();
        names.addAll(TagNormalizer.split(event.getDishTags()));
        names.addAll(TagNormalizer.split(event.getReviewTags()));
        return names;
    }

    private double meatValue(int meatType) {
        if (meatType == 3) {
            return 1.0;
        }
        return meatType == 2 ? 0.5 : 0.0;
    }

    private boolean containsAny(Set<String> names, String... keywords) {
        for (String name : names) {
            for (String keyword : keywords) {
                if (name.contains(keyword)) {
                    return true;
                }
            }
        }
        return false;
    }

    private List<String> topTags(Map<String, Double> tagScores, int limit) {
        List<Map.Entry<String, Double>> entries = new ArrayList<>(tagScores.entrySet());
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        List<String> result = new ArrayList<>();
        for (int i = 0; i < entries.size() && i < limit; i++) {
            result.add(entries.get(i).getKey());
        }
        return result;
    }

    private List<String> topCanteens(Map<String, Double> weights, int limit) {
        List<Map.Entry<String, Double>> entries = new ArrayList<>(weights.entrySet());
        entries.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));
        List<String> result = new ArrayList<>();
        for (int i = 0; i < entries.size() && i < limit; i++) {
            result.add(entries.get(i).getKey());
        }
        return result;
    }

    // ==================== 标签同步 ====================

    private Long syncFunTags(Long userId, List<String> names, String personaTagName) {
        List<Long> tagIds = new ArrayList<>();
        Long personaTagId = null;
        for (String name : names) {
            String normalized = TagNormalizer.normalize(name);
            if (normalized == null) {
                continue;
            }
            Tag tag = tagMapper.selectByScopeAndName(5, normalized);
            if (tag == null || tag.getStatus() == null || tag.getStatus() != 1) {
                continue;
            }
            tagIds.add(tag.getId());
            if (tag.getName().equals(personaTagName)) {
                personaTagId = tag.getId();
            }
        }
        tagService.syncTags(BuddyConstants.TARGET_TYPE_TASTE, userId, tagIds);
        return personaTagId;
    }

    // ==================== 出参组装 ====================

    private TasteProfileVO buildVo(SysUser user, UserTasteProfile profile, boolean self) {
        TasteProfileVO vo = new TasteProfileVO();
        vo.setUserId(user.getId());
        vo.setNickname(user.getNickname());
        vo.setAvatarChar(avatarChar(user.getNickname()));
        vo.setSelf(self);
        vo.setHidden(profile.getHidden() != null && profile.getHidden() == 1);
        vo.setDataCount(profile.getDataCount() == null ? 0 : profile.getDataCount());
        vo.setConfidence(profile.getConfidence() == null ? 0 : profile.getConfidence());
        vo.setConfidenceDesc(TasteWeight.confidenceDesc(vo.getConfidence()));
        vo.setGenerating(vo.getDataCount() < 5);
        vo.setNextUnlock(Math.max(0, 5 - vo.getDataCount()));

        vo.setPersonaCode(profile.getPersonaCode());
        vo.setPersonaName(profile.getPersonaName());
        vo.setPersonaReason(personaReason(profile));

        vo.setSpicyAvg(toDouble(profile.getSpicyAvg()));
        vo.setPriceAvg(toDouble(profile.getPriceAvg()));
        vo.setKcalAvg(profile.getKcalAvg());
        vo.setHealthScore(profile.getHealthScore());
        vo.setMeatRatio(toDouble(profile.getMeatRatio()));
        vo.setNightRatio(toDouble(profile.getNightRatio()));
        vo.setNovelty(toDouble(profile.getNovelty()));

        int[] radar = parseRadar(profile.getRadar());
        vo.setRadarValues(joinInts(radar));
        vo.setRadarLabels(TasteProfileVO.RADAR_LABELS);
        vo.setTopTags(parseStringList(profile.getTopTags()));
        vo.setCanteenTop(parseStringList(profile.getCanteenTop()));
        vo.setMealTime(parseIntMap(profile.getMealTime()));
        vo.setFunTags(funTags(user.getId(), profile.getPersonaTagId()));
        vo.setComputedAt(profile.getComputedAt() == null ? "" : profile.getComputedAt().format(TIME_FMT));
        return vo;
    }

    private List<TasteTagVO> funTags(Long userId, Long personaTagId) {
        List<TasteTagVO> result = new ArrayList<>();
        for (TagVO tag : tagRelMapper.selectTagsByTarget(BuddyConstants.TARGET_TYPE_TASTE, userId)) {
            TasteTagVO item = new TasteTagVO();
            item.setId(tag.getId());
            item.setName(tag.getName());
            item.setMain(personaTagId != null && personaTagId.equals(tag.getId()));
            result.add(item);
        }
        result.sort((a, b) -> {
            if (a.isMain() != b.isMain()) {
                return a.isMain() ? -1 : 1;
            }
            return Long.compare(a.getId() == null ? 0 : a.getId(), b.getId() == null ? 0 : b.getId());
        });
        return result;
    }

    /**
     * 人格依据按已存指标复算，不额外落库，保证快照与页面文案一致。
     */
    private String personaReason(UserTasteProfile profile) {
        int count = profile.getDataCount() == null ? 0 : profile.getDataCount();
        if (count < 5) {
            return "再记录 " + Math.max(0, 5 - count) + " 餐就能解锁";
        }
        String code = profile.getPersonaCode() == null ? "" : profile.getPersonaCode();
        switch (code) {
            case TastePersonaClassifier.CODE_NIGHT:
                return "夜间（21:00–02:00）行为占 " + pct(toDouble(profile.getNightRatio()))
                        + "，夜宵是你的主场";
            case TastePersonaClassifier.CODE_DIET:
                return parseStringList(profile.getTopTags()).contains("减脂")
                        ? "「减脂」标签进入 Top3，自律是干饭的底色"
                        : "单次热量均值约 " + profile.getKcalAvg() + " kcal，自律是干饭的底色";
            case TastePersonaClassifier.CODE_SPICY:
                return "辣度加权均值 " + one(toDouble(profile.getSpicyAvg())) + " / 3，无辣不欢";
            case TastePersonaClassifier.CODE_LIGHT:
                return "辣度加权均值 " + one(toDouble(profile.getSpicyAvg())) + " / 3，偏爱清淡";
            case TastePersonaClassifier.CODE_VALUE:
                return "客单价加权均值 " + one(toDouble(profile.getPriceAvg())) + " 元，性价比优先";
            case TastePersonaClassifier.CODE_NOVELTY:
                double novelty = toDouble(profile.getNovelty());
                return "尝鲜度 " + one(novelty) + "（不同菜品约 " + Math.round(novelty * count)
                        + " / 行为 " + count + "）";
            case TastePersonaClassifier.CODE_CARB:
                return "「面食控 / 米饭党」是你的主要口味标签，碳水给足安全感";
            default:
                return "各维度比较均衡，没有单项特别突出";
        }
    }

    private void hideDetail(TasteProfileVO vo) {
        vo.setHiddenView(true);
        vo.setPersonaCode(null);
        vo.setPersonaName(null);
        vo.setPersonaReason(null);
        vo.setSpicyAvg(null);
        vo.setPriceAvg(null);
        vo.setKcalAvg(null);
        vo.setHealthScore(null);
        vo.setMeatRatio(null);
        vo.setNightRatio(null);
        vo.setNovelty(null);
        vo.setRadarValues(null);
        vo.setTopTags(new ArrayList<>());
        vo.setFunTags(new ArrayList<>());
        vo.setCanteenTop(new ArrayList<>());
        vo.setMealTime(new LinkedHashMap<>());
        vo.setDistribution(new ArrayList<>());
    }

    // ==================== JSON 与格式 ====================

    private int[] parseRadar(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new int[]{50, 50, 50, 50, 50, 50};
        }
        try {
            return JSON.readValue(json, int[].class);
        } catch (Exception e) {
            return new int[]{50, 50, 50, 50, 50, 50};
        }
    }

    private List<String> parseStringList(String json) {
        if (json == null || json.trim().isEmpty()) {
            return new ArrayList<>();
        }
        try {
            return JSON.readValue(json, new TypeReference<List<String>>() {
            });
        } catch (Exception e) {
            return new ArrayList<>();
        }
    }

    private Map<String, Integer> parseIntMap(String json) {
        Map<String, Integer> ordered = emptyMealTime();
        if (json == null || json.trim().isEmpty()) {
            return ordered;
        }
        try {
            Map<String, Integer> parsed = JSON.readValue(json,
                    new TypeReference<LinkedHashMap<String, Integer>>() {
                    });
            for (Map.Entry<String, Integer> entry : parsed.entrySet()) {
                if (ordered.containsKey(entry.getKey())) {
                    ordered.put(entry.getKey(), entry.getValue() == null ? 0 : entry.getValue());
                }
            }
        } catch (Exception ignored) {
            // JSON 损坏时回退为全 0，页面仍可渲染
        }
        return ordered;
    }

    private String toJsonRadar(int[] radar) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < radar.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(radar[i]);
        }
        return sb.append(']').toString();
    }

    private String toJsonStringArray(List<String> values) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append('"').append(escape(values.get(i))).append('"');
        }
        return sb.append(']').toString();
    }

    private String toJsonIntMap(Map<String, Integer> values) {
        StringBuilder sb = new StringBuilder("{");
        boolean first = true;
        for (Map.Entry<String, Integer> entry : values.entrySet()) {
            if (!first) {
                sb.append(',');
            }
            first = false;
            sb.append('"').append(escape(entry.getKey())).append("\":").append(entry.getValue());
        }
        return sb.append('}').toString();
    }

    private String escape(String value) {
        if (value == null) {
            return "";
        }
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    private Map<String, Integer> emptyMealTime() {
        Map<String, Integer> map = new LinkedHashMap<>();
        map.put("早餐", 0);
        map.put("午餐", 0);
        map.put("晚餐", 0);
        map.put("夜宵", 0);
        return map;
    }

    private BigDecimal decimal(Double value, int scale) {
        return value == null ? null : BigDecimal.valueOf(value).setScale(scale, RoundingMode.HALF_UP);
    }

    private Double toDouble(BigDecimal value) {
        return value == null ? null : value.doubleValue();
    }

    private String joinInts(int[] values) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(values[i]);
        }
        return sb.toString();
    }

    private String avatarChar(String nickname) {
        if (nickname == null || nickname.isEmpty()) {
            return "干";
        }
        return nickname.substring(0, 1);
    }

    private String pct(Double ratio) {
        if (ratio == null) {
            return "0%";
        }
        return Math.round(ratio * 100) + "%";
    }

    private String one(Double value) {
        return value == null ? "0.0" : String.format("%.1f", value);
    }
}
