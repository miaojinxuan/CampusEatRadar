package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.service.BottleService;
import com.fugs.eat.vo.BottleVO;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * 漂流瓶 JSON 接口：换一批与今日列表。
 */
@RestController
@RequestMapping("/api/bottle")
public class BottleApiController {

    @Autowired
    private BottleService bottleService;

    @GetMapping("/today")
    public Result<List<BottleVO>> today(HttpSession session) {
        return Result.ok(bottleService.today(current(session).getId()));
    }

    @PostMapping("/refresh")
    public Result<List<BottleVO>> refresh(HttpSession session) {
        return Result.ok(bottleService.refresh(current(session).getId()));
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
