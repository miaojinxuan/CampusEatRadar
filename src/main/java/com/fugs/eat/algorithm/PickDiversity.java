package com.fugs.eat.algorithm;

import com.fugs.eat.vo.PickCandidateVO;
import com.fugs.eat.vo.PickHistoryItem;

import java.util.ArrayList;
import java.util.List;

/**
 * 摇一摇类型多样性规则。
 *
 * <p>只依赖内存中的最近结果，不读写数据库。
 * 硬过滤负责“上一次同类型、连续饮品、最近同菜”，
 * 软惩罚负责“最近几次同类型、同档口”的权重衰减。</p>
 */
public final class PickDiversity {

    private PickDiversity() {
    }

    public static PickType typeOf(PickCandidateVO candidate) {
        if (candidate == null) {
            return PickType.OTHER;
        }
        return PickTypeResolver.resolve(candidate.getStallCategory());
    }

    /**
     * 硬性过滤：上一次同类型、最近 3 次同菜、最近 3 次已出现 2 次饮品。
     * 过滤后为空时返回原列表，保证任何条件下都能摇出结果。
     */
    public static List<PickCandidateVO> hardFilter(List<PickCandidateVO> candidates,
                                                   List<PickHistoryItem> history) {
        if (candidates == null || candidates.isEmpty() || history == null || history.isEmpty()) {
            return candidates;
        }
        PickHistoryItem last = history.get(0);
        boolean hasOtherType = false;
        boolean hasNonRecentDish = false;
        for (PickCandidateVO candidate : candidates) {
            if (typeOf(candidate) != last.getType()) {
                hasOtherType = true;
            }
            if (!isRecentDish(candidate, history, 3)) {
                hasNonRecentDish = true;
            }
        }
        boolean hasFood = candidates.stream().anyMatch(c -> !typeOf(c).isDrink());
        int drinkCount = countDrinks(history, 3);

        List<PickCandidateVO> filtered = new ArrayList<>();
        for (PickCandidateVO candidate : candidates) {
            PickType type = typeOf(candidate);
            if (hasOtherType && type == last.getType()) {
                continue;
            }
            if (drinkCount >= 2 && type.isDrink() && hasFood) {
                continue;
            }
            if (hasNonRecentDish && isRecentDish(candidate, history, 3)) {
                continue;
            }
            filtered.add(candidate);
        }
        return filtered.isEmpty() ? candidates : filtered;
    }

    /**
     * 类型权重系数：上一次为 0，上上次 0.25，第三次 0.55，第四/五次 0.8；
     * 最近 5 次出现 2 次再乘 0.5，出现 3 次再乘 0.2。
     */
    public static double typePenalty(PickType type, List<PickHistoryItem> history, int hour) {
        if (type == null || history == null || history.isEmpty()) {
            return timeFactor(type, hour);
        }
        double penalty = 1.0;
        int max = Math.min(5, history.size());
        for (int i = 0; i < max; i++) {
            if (history.get(i).getType() != type) {
                continue;
            }
            if (i == 0) {
                return 0;
            }
            if (i == 1) {
                penalty = Math.min(penalty, 0.25);
            } else if (i == 2) {
                penalty = Math.min(penalty, 0.55);
            } else {
                penalty = Math.min(penalty, 0.8);
            }
        }
        int count = countType(history, type, 5);
        if (count >= 3) {
            penalty *= 0.2;
        } else if (count >= 2) {
            penalty *= 0.5;
        }
        if (type.isDrink()) {
            int drinks = countDrinks(history, 3);
            if (drinks >= 2) {
                return 0;
            }
            if (drinks == 1) {
                penalty *= 0.2;
            }
        }
        return penalty * timeFactor(type, hour);
    }

    /** 菜品级衰减：最近 3 次同菜为 0，最近 2 次同档口为 0.6。 */
    public static double dishPenalty(PickCandidateVO candidate, List<PickHistoryItem> history) {
        if (candidate == null || history == null || history.isEmpty()) {
            return 1.0;
        }
        if (isRecentDish(candidate, history, 3)) {
            return 0;
        }
        if (isRecentStall(candidate, history, 2)) {
            return 0.6;
        }
        return 1.0;
    }

    public static boolean isRecentDish(PickCandidateVO candidate,
                                       List<PickHistoryItem> history, int window) {
        if (candidate == null || candidate.getId() == null || history == null) {
            return false;
        }
        int max = Math.min(window, history.size());
        for (int i = 0; i < max; i++) {
            if (candidate.getId().equals(history.get(i).getDishId())) {
                return true;
            }
        }
        return false;
    }

    public static boolean isRecentStall(PickCandidateVO candidate,
                                        List<PickHistoryItem> history, int window) {
        if (candidate == null || candidate.getStallId() == null || history == null) {
            return false;
        }
        int max = Math.min(window, history.size());
        for (int i = 0; i < max; i++) {
            if (candidate.getStallId().equals(history.get(i).getStallId())) {
                return true;
            }
        }
        return false;
    }

    private static int countType(List<PickHistoryItem> history, PickType type, int window) {
        int count = 0;
        int max = Math.min(window, history.size());
        for (int i = 0; i < max; i++) {
            if (history.get(i).getType() == type) {
                count++;
            }
        }
        return count;
    }

    private static int countDrinks(List<PickHistoryItem> history, int window) {
        int count = 0;
        int max = Math.min(window, history.size());
        for (int i = 0; i < max; i++) {
            if (history.get(i).isDrink()) {
                count++;
            }
        }
        return count;
    }

    /** 餐段微调：早餐/夜宵只在对应时段加权，轻食和饮品在午间略升。 */
    private static double timeFactor(PickType type, int hour) {
        if (type == null) {
            return 1.0;
        }
        switch (type) {
            case BREAKFAST:
                return (hour >= 5 && hour <= 10) ? 1.2 : 0.8;
            case NIGHT:
                return (hour >= 21 || hour <= 2) ? 1.2 : 0.8;
            case LIGHT:
                return (hour >= 11 && hour <= 13) ? 1.1 : 1.0;
            case DRINK:
                return (hour >= 12 && hour <= 15) ? 1.1 : 1.0;
            default:
                return 1.0;
        }
    }
}
