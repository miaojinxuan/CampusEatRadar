package com.fugs.eat.service.highlight;

import com.fugs.eat.algorithm.ThreeCardScoringFunction;
import com.fugs.eat.common.enums.MealTypeEnum;
import com.fugs.eat.dto.PickDTO;
import com.fugs.eat.entity.UserTasteProfile;
import com.fugs.eat.mapper.HighlightMapper;
import com.fugs.eat.mapper.PickLogMapper;
import com.fugs.eat.mapper.UserTasteProfileMapper;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.ThreeCardCandidateVO;
import com.fugs.eat.vo.ThreeCardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 三张卡决策器：稳稳的幸福 / 今天尝鲜 / 轻负担。
 *
 * <p>候选集来自现有菜品与摇一摇条件，打分全部走
 * {@link ThreeCardScoringFunction}；只读推荐，不写推荐结果。
 * 用户口味画像只读取近价与辣度均值，用于计算口味匹配。</p>
 */
@Service
public class ThreeCardService {

    private static final int CANDIDATE_LIMIT = 200;
    private static final int RECENT_HOURS = 24;
    private static final int DISLIKE_DAYS = 14;

    @Autowired
    private HighlightMapper highlightMapper;

    @Autowired
    private PickLogMapper pickLogMapper;

    @Autowired
    private UserTasteProfileMapper tasteProfileMapper;

    @Value("${highlight.three-cards.enabled:true}")
    private boolean enabled;

    /** 生成三张卡；候选不足 3 道时返回实际数量，由前端回落到原摇一摇结果。 */
    public List<ThreeCardVO> cards(PickDTO dto, LoginUserVO user) {
        if (!enabled || user == null) {
            return Collections.emptyList();
        }
        PickDTO query = normalize(dto);

        List<ThreeCardCandidateVO> candidates =
                highlightMapper.selectThreeCardCandidates(query, CANDIDATE_LIMIT);
        if (candidates == null || candidates.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> disliked = new HashSet<>(pickLogMapper.selectDislikedDishIds(user.getId(), DISLIKE_DAYS));
        Set<Long> recent = new HashSet<>(pickLogMapper.selectRecentDishIds(user.getId(), RECENT_HOURS));
        UserTasteProfile profile = tasteProfileMapper.selectByUserId(user.getId());
        BigDecimal spicyAvg = profile == null ? null : profile.getSpicyAvg();
        BigDecimal priceAvg = profile == null ? null : profile.getPriceAvg();

        List<ScoredCandidate> pool = new ArrayList<>(candidates.size());
        for (ThreeCardCandidateVO candidate : candidates) {
            if (candidate.getDishId() == null || disliked.contains(candidate.getDishId())) {
                continue;
            }
            pool.add(score(candidate, query.getMaxPrice(), spicyAvg, priceAvg,
                    recent.contains(candidate.getDishId())));
        }
        if (pool.isEmpty()) {
            return Collections.emptyList();
        }

        Set<Long> used = new HashSet<>();
        List<ThreeCardVO> result = new ArrayList<>(3);
        pick(pool, used, result, ThreeCardScoringFunction.TYPE_STEADY);
        pick(pool, used, result, ThreeCardScoringFunction.TYPE_FRESH);
        pick(pool, used, result, ThreeCardScoringFunction.TYPE_LIGHT);

        List<ThreeCardVO> finalResult = result.isEmpty()
                ? Collections.emptyList() : Collections.unmodifiableList(result);
        return finalResult;
    }

    private PickDTO normalize(PickDTO dto) {
        PickDTO query = new PickDTO();
        if (dto != null) {
            query.setMealType(dto.getMealType());
            query.setCanteenId(dto.getCanteenId());
            query.setMaxPrice(dto.getMaxPrice());
            query.setNoSpicy(dto.getNoSpicy());
        }
        if (query.getMealType() == null
                || MealTypeEnum.fromCode(query.getMealType()) == null) {
            query.setMealType(MealTypeEnum.guessByHour(LocalTime.now().getHour()).getCode());
        }
        return query;
    }

    private ScoredCandidate score(ThreeCardCandidateVO candidate, BigDecimal budget,
                                  BigDecimal spicyAvg, BigDecimal priceAvg, boolean recent) {
        double quality = ThreeCardScoringFunction
                .quality(candidate.getBayesScore(), candidate.getScoreCnt());
        double budgetFit = ThreeCardScoringFunction
                .budgetFit(candidate.getPrice(), budget, priceAvg);
        double taste = ThreeCardScoringFunction
                .tasteMatch(candidate.getSpicyLevel(), spicyAvg, candidate.getPrice(), priceAvg);
        double freshness = ThreeCardScoringFunction
                .freshness(candidate.getPickCnt(), candidate.getScoreCnt(), recent);
        double health = ThreeCardScoringFunction
                .health(candidate.getKcal(), candidate.getProtein());
        return new ScoredCandidate(candidate, quality, taste, budgetFit, freshness, health);
    }

    private void pick(List<ScoredCandidate> pool, Set<Long> used, List<ThreeCardVO> result, String type) {
        ScoredCandidate best = null;
        double bestScore = -1;
        for (ScoredCandidate candidate : pool) {
            Long id = candidate.vo.getDishId();
            if (used.contains(id)) {
                continue;
            }
            double value = ThreeCardScoringFunction
                    .score(type, candidate.quality, candidate.taste,
                            candidate.budget, candidate.freshness, candidate.health);
            if (value > bestScore) {
                bestScore = value;
                best = candidate;
            }
        }
        if (best == null) {
            return;
        }
        used.add(best.vo.getDishId());
        result.add(toVO(best.vo, type));
    }

    private ThreeCardVO toVO(ThreeCardCandidateVO candidate, String type) {
        ThreeCardVO vo = new ThreeCardVO();
        vo.setType(type);
        vo.setTypeName(ThreeCardScoringFunction.typeName(type));
        vo.setDishId(candidate.getDishId());
        vo.setName(candidate.getName());
        vo.setPrice(candidate.getPrice());
        vo.setImageUrl(candidate.getImageUrl());
        vo.setCanteenName(candidate.getCanteenName());
        vo.setStallName(candidate.getStallName());
        vo.setFloorNo(candidate.getFloorNo());
        vo.setBayesScore(candidate.getBayesScore());
        vo.setKcal(candidate.getKcal());
        vo.setProtein(candidate.getProtein());
        vo.setReason(buildReason(candidate, type));
        return vo;
    }

    private String buildReason(ThreeCardCandidateVO candidate, String type) {
        StringBuilder sb = new StringBuilder();
        if (ThreeCardScoringFunction.TYPE_FRESH.equals(type)) {
            sb.append("最近少人摇，换换口味");
        } else if (ThreeCardScoringFunction.TYPE_LIGHT.equals(type)) {
            if (candidate.getKcal() != null && candidate.getKcal() > 0) {
                sb.append("约 ").append(candidate.getKcal()).append(" 千卡");
                if (candidate.getProtein() != null) {
                    sb.append(" · 蛋白质 ").append(candidate.getProtein()).append("g");
                }
            } else {
                sb.append("做法清淡，负担小");
            }
        } else {
            if (candidate.getBayesScore() != null) {
                sb.append("口碑分 ").append(candidate.getBayesScore());
            } else {
                sb.append("口碑稳定");
            }
        }
        if (candidate.getCanteenName() != null) {
            sb.append(" · ").append(candidate.getCanteenName());
        }
        if (candidate.getStallName() != null) {
            sb.append(" ").append(candidate.getStallName());
        }
        return sb.toString();
    }

    /** 候选打分明细：保留各维度原始分，按卡类型现场加权。 */    private static final class ScoredCandidate {

        private final ThreeCardCandidateVO vo;
        private final double quality;
        private final double taste;
        private final double budget;
        private final double freshness;
        private final double health;

        private ScoredCandidate(ThreeCardCandidateVO vo, double quality, double taste,
                                double budget, double freshness, double health) {
            this.vo = vo;
            this.quality = quality;
            this.taste = taste;
            this.budget = budget;
            this.freshness = freshness;
            this.health = health;
        }
    }
}
