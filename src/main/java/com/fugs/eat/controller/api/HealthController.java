package com.fugs.eat.controller.api;

import com.fugs.eat.common.result.Result;
import com.fugs.eat.util.DateUtil;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 健康检查，GET /api/health，公开；用于验证 JSON 序列化、统一返回体与全局异常链路。
 */
@RestController
public class HealthController {

    @GetMapping("/api/health")
    public Result<Map<String, Object>> health() {
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("status", "UP");
        data.put("time", DateUtil.format(LocalDateTime.now()));
        return Result.ok(data);
    }
}
