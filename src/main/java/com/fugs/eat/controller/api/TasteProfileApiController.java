package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.TastePersonaDistVO;
import com.fugs.eat.vo.TasteProfileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 干饭画像 JSON 接口（需登录）。
 * hidden=1 时非本人只返回 hidden=true 与空明细，判断在服务端。
 */
@RestController
@RequestMapping("/api")
public class TasteProfileApiController {

    @Autowired
    private TasteProfileService tasteProfileService;

    @GetMapping("/user/{id}/taste")
    public Result<TasteProfileVO> taste(@PathVariable Long id, HttpSession session) {
        return Result.ok(tasteProfileService.getProfile(id, current(session).getId()));
    }

    @GetMapping("/user/{id}/radar")
    public Result<Map<String, Object>> radar(@PathVariable Long id, HttpSession session) {
        TasteProfileVO taste = tasteProfileService.getProfile(id, current(session).getId());
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("hidden", taste.isHiddenView());
        data.put("labels", java.util.Arrays.asList(TasteProfileVO.RADAR_LABELS.split(",")));
        List<Integer> values = new ArrayList<>();
        if (!taste.isHiddenView() && taste.getRadarValues() != null) {
            for (String part : taste.getRadarValues().split(",")) {
                values.add(Integer.parseInt(part));
            }
        }
        data.put("values", values);
        return Result.ok(data);
    }

    @GetMapping("/taste/persona/distribution")
    public Result<List<TastePersonaDistVO>> distribution() {
        return Result.ok(tasteProfileService.distribution(5));
    }

    @PostMapping("/user/taste/refresh")
    public Result<TasteProfileVO> refresh(HttpSession session) {
        return Result.ok(tasteProfileService.refresh(current(session).getId()));
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
