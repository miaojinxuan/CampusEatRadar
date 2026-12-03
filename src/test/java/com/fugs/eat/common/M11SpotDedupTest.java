package com.fugs.eat.common;

import com.fugs.eat.util.SpotDedupUtil;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotEquals;

/**
 * 宝藏查重单元测试：NFKC 归一化 + SHA-256 摘要。
 */
public class M11SpotDedupTest {

    @Test
    public void normalizeIgnoresSpacesSuffixAndCase() {
        assertEquals(SpotDedupUtil.normalize("后街炸鸡店"),
                SpotDedupUtil.normalize(" 后街炸鸡 "));
        assertEquals(SpotDedupUtil.normalize("Abc Coffee"),
                SpotDedupUtil.normalize("abc coffee"));
    }

    @Test
    public void hashIsStableAndAddressSensitive() {
        String a = SpotDedupUtil.hash("后街炸鸡", "东门后街 12 号");
        String b = SpotDedupUtil.hash("后街炸鸡店", "东门后街12号");
        assertEquals(a, b);
        assertNotEquals(a, SpotDedupUtil.hash("后街炸鸡", "东门后街 13 号"));
    }
}
