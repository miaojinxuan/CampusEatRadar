package com.fugs.eat.common;

import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.exception.GlobalExceptionHandler;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.controller.api.HealthController;
import com.fugs.eat.filter.SecurityHeaderFilter;
import com.fugs.eat.util.MaskUtil;
import org.junit.Test;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.web.servlet.ModelAndView;

import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

/**
 * M0 冒烟测试：不启动 Spring / Tomcat，只验证基座能力。
 */
public class M0SmokeTest {

    @Test
    public void resultAndPageResult() {
        Result<String> ok = Result.ok("data");
        assertEquals(0, ok.getCode());
        assertTrue(ok.isSuccess());
        assertEquals("data", ok.getData());

        Result<Void> fail = Result.fail(ResultCode.UNAUTHORIZED);
        assertEquals(40101, fail.getCode());
        assertFalse(fail.isSuccess());

        PageResult<String> page = PageResult.of(0, 1, 10, null);
        assertNotNull(page.getList());
        assertTrue(page.getList().isEmpty());
    }

    @Test
    public void maskUtil() {
        assertEquals("138****5678", MaskUtil.maskPhone("13812345678"));
        assertEquals("110101********1234", MaskUtil.maskIdCard("110101199001011234"));
        assertEquals("a***@qq.com", MaskUtil.maskEmail("abc@qq.com"));
        assertEquals("电话138****5678", MaskUtil.maskSensitive("电话13812345678"));
    }

    @Test
    public void localCacheTtlAndCounter() throws Exception {
        LocalCache<String, String> cache = new LocalCache<>();
        cache.put("k", "v", 50);
        assertEquals("v", cache.get("k"));
        Thread.sleep(80);
        assertNull(cache.get("k"));

        assertEquals(1, cache.increment("c", 1000));
        assertEquals(2, cache.increment("c", 1000));
        assertEquals(3, cache.increment("c", 1000));
    }

    @Test
    public void securityHeaders() throws Exception {
        SecurityHeaderFilter filter = new SecurityHeaderFilter();
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (req, res) -> {
        });

        assertEquals("DENY", response.getHeader("X-Frame-Options"));
        assertEquals("nosniff", response.getHeader("X-Content-Type-Options"));
        assertNotNull(response.getHeader("Content-Security-Policy"));
        assertNotNull(response.getHeader("Referrer-Policy"));
    }

    @Test
    public void healthController() {
        Result<Map<String, Object>> result = new HealthController().health();
        assertEquals(0, result.getCode());
        assertEquals("UP", result.getData().get("status"));
    }

    @Test
    public void globalExceptionJsonAndPage() {
        GlobalExceptionHandler handler = new GlobalExceptionHandler();

        MockHttpServletRequest apiRequest = new MockHttpServletRequest("GET", "/api/m0-test");
        ResponseEntity<?> response = (ResponseEntity<?>) handler.handleBusiness(
                new BusinessException(ResultCode.FORBIDDEN), apiRequest);
        assertEquals(403, response.getStatusCodeValue());
        Result<?> body = (Result<?>) response.getBody();
        assertNotNull(body);
        assertEquals(ResultCode.FORBIDDEN.getCode(), body.getCode());

        MockHttpServletRequest pageRequest = new MockHttpServletRequest("GET", "/dish/1");
        Object pageResult = handler.handleBusiness(new BusinessException("菜品不存在"), pageRequest);
        assertTrue(pageResult instanceof ModelAndView);
    }
}
