package com.fugs.eat.common;

import com.fugs.eat.common.log.MaskingPatternLayout;
import com.fugs.eat.interceptor.SqlGuardInterceptor;
import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

/**
 * M10：SQL 无 WHERE 防护与日志脱敏。
 */
public class M10HardenTest {

    @Test
    public void updateWithoutWhereIsDangerous() {
        assertTrue(SqlGuardInterceptor.dangerous("UPDATE dish SET status = 0"));
        assertTrue(SqlGuardInterceptor.dangerous("delete from review"));
        assertTrue(SqlGuardInterceptor.dangerous("  DELETE\nFROM favorite  "));
    }

    @Test
    public void writeWithWhereIsSafe() {
        assertFalse(SqlGuardInterceptor.dangerous("UPDATE dish SET status = 0 WHERE id = ?"));
        assertFalse(SqlGuardInterceptor.dangerous("delete from favorite where user_id = ? and dish_id = ?"));
        assertFalse(SqlGuardInterceptor.dangerous("INSERT INTO favorite (user_id, dish_id) VALUES (?, ?)"));
        assertFalse(SqlGuardInterceptor.dangerous("SELECT * FROM review"));
    }

    @Test
    public void logMaskHidesPhoneAndIdCard() {
        String masked = MaskingPatternLayout.mask("手机 13800138000，身份证 350102199001011234");
        assertTrue(masked.contains("138****8000"));
        assertTrue(masked.contains("350102********1234"));
        assertEquals("普通日志 2026 年 11 月", MaskingPatternLayout.mask("普通日志 2026 年 11 月"));
    }
}
