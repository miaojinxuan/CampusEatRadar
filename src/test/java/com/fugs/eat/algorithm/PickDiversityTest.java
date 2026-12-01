package com.fugs.eat.algorithm;

import com.fugs.eat.vo.PickCandidateVO;
import com.fugs.eat.vo.PickHistoryItem;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

/**
 * 摇一摇类型冷却：硬过滤、软惩罚与降级。
 */
public class PickDiversityTest {

    @Test
    public void hardFilterRemovesLastTypeWhenAlternativeExists() {
        List<PickCandidateVO> candidates = Arrays.asList(
                dish(1L, 10L, "盖饭"),
                dish(2L, 11L, "面食"));
        List<PickHistoryItem> history = Arrays.asList(
                history(PickType.RICE, 1L, 10L));

        List<PickCandidateVO> filtered = PickDiversity.hardFilter(candidates, history);

        assertEquals(1, filtered.size());
        assertEquals(PickType.NOODLE, PickDiversity.typeOf(filtered.get(0)));
    }

    @Test
    public void hardFilterKeepsLastTypeWhenItIsTheOnlyOption() {
        List<PickCandidateVO> candidates = Arrays.asList(dish(1L, 10L, "盖饭"));
        List<PickHistoryItem> history = Arrays.asList(history(PickType.RICE, 1L, 10L));

        List<PickCandidateVO> filtered = PickDiversity.hardFilter(candidates, history);

        assertEquals(1, filtered.size());
        assertEquals(PickType.RICE, PickDiversity.typeOf(filtered.get(0)));
    }

    @Test
    public void hardFilterRemovesRecentDishButKeepsAnotherDishInSameType() {
        List<PickCandidateVO> candidates = Arrays.asList(
                dish(1L, 10L, "盖饭"),
                dish(2L, 10L, "盖饭"));
        List<PickHistoryItem> history = Arrays.asList(history(PickType.RICE, 1L, 10L));

        List<PickCandidateVO> filtered = PickDiversity.hardFilter(candidates, history);

        assertEquals(1, filtered.size());
        assertEquals(Long.valueOf(2L), filtered.get(0).getId());
    }

    @Test
    public void hardFilterBlocksDrinkAfterTwoDrinksInThreePicks() {
        List<PickCandidateVO> candidates = Arrays.asList(
                dish(1L, 10L, "饮品"),
                dish(2L, 11L, "盖饭"));
        List<PickHistoryItem> history = Arrays.asList(
                history(PickType.DRINK, 1L, 10L),
                history(PickType.RICE, 2L, 11L),
                history(PickType.DRINK, 3L, 10L));

        List<PickCandidateVO> filtered = PickDiversity.hardFilter(candidates, history);

        assertEquals(1, filtered.size());
        assertEquals(PickType.RICE, PickDiversity.typeOf(filtered.get(0)));
    }

    @Test
    public void hardFilterKeepsDrinkWhenThereIsNoFood() {
        List<PickCandidateVO> candidates = Arrays.asList(dish(1L, 10L, "饮品"));
        List<PickHistoryItem> history = Arrays.asList(history(PickType.DRINK, 1L, 10L));

        List<PickCandidateVO> filtered = PickDiversity.hardFilter(candidates, history);

        assertEquals(1, filtered.size());
        assertEquals(PickType.DRINK, PickDiversity.typeOf(filtered.get(0)));
    }

    @Test
    public void typePenaltyDropsForRecentSameType() {
        List<PickHistoryItem> last = Arrays.asList(history(PickType.RICE, 1L, 10L));
        List<PickHistoryItem> second = Arrays.asList(
                history(PickType.NOODLE, 2L, 11L),
                history(PickType.RICE, 1L, 10L));
        List<PickHistoryItem> third = Arrays.asList(
                history(PickType.NOODLE, 2L, 11L),
                history(PickType.SNACK, 3L, 12L),
                history(PickType.RICE, 1L, 10L));

        assertEquals(0.0, PickDiversity.typePenalty(PickType.RICE, last, 12), 0.0001);
        assertEquals(0.25, PickDiversity.typePenalty(PickType.RICE, second, 12), 0.0001);
        assertEquals(0.55, PickDiversity.typePenalty(PickType.RICE, third, 12), 0.0001);
    }

    @Test
    public void typePenaltyCountsRepeatedTypesInRecentFive() {
        List<PickHistoryItem> history = Arrays.asList(
                history(PickType.NOODLE, 4L, 13L),
                history(PickType.RICE, 3L, 10L),
                history(PickType.NOODLE, 2L, 13L),
                history(PickType.RICE, 1L, 10L));

        double penalty = PickDiversity.typePenalty(PickType.RICE, history, 12);

        assertEquals(0.125, penalty, 0.0001);
    }

    @Test
    public void drinkPenaltyBlocksAfterTwoDrinks() {
        List<PickHistoryItem> history = Arrays.asList(
                history(PickType.RICE, 3L, 11L),
                history(PickType.DRINK, 2L, 10L),
                history(PickType.DRINK, 1L, 10L));

        assertEquals(0.0, PickDiversity.typePenalty(PickType.DRINK, history, 12), 0.0001);
    }

    @Test
    public void dishPenaltyHandlesRecentDishAndStall() {
        PickCandidateVO candidate = dish(7L, 3L, "盖饭");

        assertEquals(0.0, PickDiversity.dishPenalty(candidate,
                Arrays.asList(history(PickType.RICE, 7L, 3L))), 0.0001);
        assertEquals(0.6, PickDiversity.dishPenalty(candidate,
                Arrays.asList(history(PickType.RICE, 8L, 3L))), 0.0001);
        assertEquals(1.0, PickDiversity.dishPenalty(candidate,
                Arrays.asList(history(PickType.RICE, 8L, 4L))), 0.0001);
    }

    @Test
    public void hardFilterReturnsOriginalListWhenHistoryIsEmpty() {
        List<PickCandidateVO> candidates = Arrays.asList(dish(1L, 10L, "盖饭"));
        List<PickCandidateVO> filtered = PickDiversity.hardFilter(candidates, null);

        assertTrue(filtered == candidates);
    }

    private PickCandidateVO dish(Long id, Long stallId, String category) {
        PickCandidateVO candidate = new PickCandidateVO();
        candidate.setId(id);
        candidate.setStallId(stallId);
        candidate.setStallCategory(category);
        return candidate;
    }

    private PickHistoryItem history(PickType type, Long dishId, Long stallId) {
        return new PickHistoryItem(type, dishId, stallId, 2);
    }
}
