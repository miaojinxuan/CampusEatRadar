package com.fugs.eat.algorithm;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * 档口分类到摇一摇大类的映射。
 */
public class PickTypeResolverTest {

    @Test
    public void mapsKnownStallCategories() {
        assertEquals(PickType.RICE, PickTypeResolver.resolve("盖饭"));
        assertEquals(PickType.RICE, PickTypeResolver.resolve("炒饭"));
        assertEquals(PickType.NOODLE, PickTypeResolver.resolve("面食"));
        assertEquals(PickType.NOODLE, PickTypeResolver.resolve("米线"));
        assertEquals(PickType.HOTPOT, PickTypeResolver.resolve("麻辣烫"));
        assertEquals(PickType.STIR, PickTypeResolver.resolve("小炒"));
        assertEquals(PickType.SNACK, PickTypeResolver.resolve("小吃"));
        assertEquals(PickType.SNACK, PickTypeResolver.resolve("烧烤"));
        assertEquals(PickType.LIGHT, PickTypeResolver.resolve("轻食"));
        assertEquals(PickType.BREAKFAST, PickTypeResolver.resolve("早餐"));
        assertEquals(PickType.DRINK, PickTypeResolver.resolve("饮品"));
        assertEquals(PickType.NIGHT, PickTypeResolver.resolve("夜宵"));
    }

    @Test
    public void unknownOrBlankFallsBackToOther() {
        assertEquals(PickType.OTHER, PickTypeResolver.resolve(null));
        assertEquals(PickType.OTHER, PickTypeResolver.resolve("  "));
        assertEquals(PickType.OTHER, PickTypeResolver.resolve("综合"));
    }
}
