package com.fugs.eat.algorithm;

import com.fugs.eat.dto.TasteAggregateDTO;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * M14 画像口径单测：衰减、置信度、8 种人格边界、雷达收缩与趣味标签。
 */
public class M14TasteProfileTest {

    @Test
    public void decayUsesNinetyDayHalfLife() {
        assertEquals(5.0, TasteWeight.decay(5, 0), 0.0001);
        assertEquals(2.5, TasteWeight.decay(5, 90), 0.0001);
        assertEquals(1.25, TasteWeight.decay(5, 180), 0.0001);
        assertEquals(5.0, TasteWeight.decay(5, -3), 0.0001);
    }

    @Test
    public void confidenceBands() {
        assertEquals(0, TasteWeight.confidence(0));
        assertEquals(0, TasteWeight.confidence(4));
        assertEquals(1, TasteWeight.confidence(5));
        assertEquals(1, TasteWeight.confidence(19));
        assertEquals(2, TasteWeight.confidence(20));
        assertEquals(2, TasteWeight.confidence(49));
        assertEquals(3, TasteWeight.confidence(50));
    }

    @Test
    public void generatingForFewerThanFiveEvents() {
        TasteAggregateDTO a = base();
        a.setDataCount(4);
        TastePersonaClassifier.Persona persona = TastePersonaClassifier.classify(a);
        assertEquals(TastePersonaClassifier.CODE_GENERATING, persona.getCode());
        assertNull(persona.getTag());
        assertTrue(persona.getReason().contains("再记录 1 餐"));
        assertTrue(TastePersonaClassifier.selectFunTags(a, persona).isEmpty());
    }

    @Test
    public void classifyNightFirst() {
        TasteAggregateDTO a = base();
        a.setNightRatio(0.30);
        assertEquals(TastePersonaClassifier.CODE_NIGHT,
                TastePersonaClassifier.classify(a).getCode());
    }

    @Test
    public void classifyDietByTopTag() {
        TasteAggregateDTO a = base();
        a.setTopTags(Arrays.asList("减脂", "清淡"));
        assertEquals(TastePersonaClassifier.CODE_DIET,
                TastePersonaClassifier.classify(a).getCode());
    }

    @Test
    public void classifyDietByCalories() {
        TasteAggregateDTO a = base();
        a.setKcalAvg(500d);
        assertEquals(TastePersonaClassifier.CODE_DIET,
                TastePersonaClassifier.classify(a).getCode());
    }

    @Test
    public void classifySpicy() {
        TasteAggregateDTO a = base();
        a.setSpicyAvg(2.2);
        assertEquals(TastePersonaClassifier.CODE_SPICY,
                TastePersonaClassifier.classify(a).getCode());
    }

    @Test
    public void classifyLight() {
        TasteAggregateDTO a = base();
        a.setSpicyAvg(0.8);
        assertEquals(TastePersonaClassifier.CODE_LIGHT,
                TastePersonaClassifier.classify(a).getCode());
    }

    @Test
    public void classifyValue() {
        TasteAggregateDTO a = base();
        a.setPriceAvg(10d);
        assertEquals(TastePersonaClassifier.CODE_VALUE,
                TastePersonaClassifier.classify(a).getCode());
    }

    @Test
    public void classifyNovelty() {
        TasteAggregateDTO a = base();
        a.setNovelty(0.6);
        assertEquals(TastePersonaClassifier.CODE_NOVELTY,
                TastePersonaClassifier.classify(a).getCode());
    }

    @Test
    public void classifyCarb() {
        TasteAggregateDTO a = base();
        a.setCarbTagRatio(0.3);
        assertEquals(TastePersonaClassifier.CODE_CARB,
                TastePersonaClassifier.classify(a).getCode());
    }

    @Test
    public void classifyBalancedFallback() {
        assertEquals(TastePersonaClassifier.CODE_BALANCED,
                TastePersonaClassifier.classify(base()).getCode());
    }

    @Test
    public void radarShrinksToFiftyWithFewSamples() {
        assertEquals(50, TasteRadarCalculator.shrink(100, 0));
        assertEquals(75, TasteRadarCalculator.shrink(100, 10));
        assertEquals(100, TasteRadarCalculator.shrink(100, 20));
        assertEquals(0, TasteRadarCalculator.shrink(0, 50));
    }

    @Test
    public void radarFullSampleIsRaw() {
        TasteAggregateDTO a = new TasteAggregateDTO();
        a.setDataCount(20);
        a.setSpicyAvg(3d);
        a.setMeatRatio(1d);
        a.setPriceAvg(5d);
        a.setNovelty(1d);
        a.setNightRatio(1d);
        a.setKcalAvg(400d);
        a.setLightTagRatio(1d);
        int[] radar = TasteRadarCalculator.calculate(a);
        for (int value : radar) {
            assertEquals(100, value);
        }
    }

    @Test
    public void healthMapsCaloriesAndLightTags() {
        TasteAggregateDTO high = new TasteAggregateDTO();
        high.setKcalAvg(900d);
        assertEquals(0, TasteRadarCalculator.healthRaw(high), 0.001);

        TasteAggregateDTO low = new TasteAggregateDTO();
        low.setKcalAvg(400d);
        assertEquals(100, TasteRadarCalculator.healthRaw(low), 0.001);

        TasteAggregateDTO mixed = new TasteAggregateDTO();
        mixed.setKcalAvg(650d);
        mixed.setLightTagRatio(0.5);
        // 50 + 7.5
        assertEquals(57.5, TasteRadarCalculator.healthRaw(mixed), 0.001);
    }

    @Test
    public void funTagsKeepMainFirstAndNoDuplicatePersona() {
        TasteAggregateDTO a = base();
        a.setDataCount(30);
        a.setNightRatio(0.4);
        a.setSpicyAvg(3d);
        a.setPriceAvg(9.9);
        a.setMeatRatio(0.7);
        a.setNovelty(0.7);
        a.setDistinctCanteenCount(3);
        a.setLightTagRatio(0.1);
        TastePersonaClassifier.Persona persona = TastePersonaClassifier.classify(a);
        List<String> tags = TastePersonaClassifier.selectFunTags(a, persona);
        assertEquals(persona.getTag(), tags.get(0));
        assertTrue(tags.size() <= 6);
        long personaTagCount = tags.stream()
                .filter(TastePersonaClassifier.PERSONA_TAG_NAMES::contains)
                .count();
        assertEquals(1, personaTagCount);
        assertFalse(tags.contains(null));
    }

    private TasteAggregateDTO base() {
        TasteAggregateDTO a = new TasteAggregateDTO();
        a.setDataCount(10);
        a.setNightRatio(0);
        a.setSpicyAvg(1.5);
        a.setPriceAvg(15d);
        a.setNovelty(0.3);
        a.setMeatRatio(0.4);
        return a;
    }
}
