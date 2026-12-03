package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.PickDTO;
import com.fugs.eat.service.PickService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.PickResultVO;
import com.fugs.eat.vo.TodayPickVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

/**
 * 摇一摇 JSON 接口（需登录），前缀 /api/pick：抽样、今日食签、连续天数、吃过确认、反馈。
 * 未登录由 LoginInterceptor 返回 401 JSON；pick 以 reqId 幂等并写 pick_log。
 */
@RestController
@RequestMapping("/api/pick")
public class PickApiController {

    @Autowired
    private PickService pickService;

    /** reqId 相同则重放上次结果，避免前端重试重复摇；每分钟限流。 */
    @PostMapping
    public Result<PickResultVO> pick(PickDTO dto, HttpSession session) {
        return Result.ok(pickService.pick(dto, current(session)));
    }

    @GetMapping("/today")
    public Result<TodayPickVO> today(HttpSession session) {
        return Result.ok(pickService.today(current(session)));
    }

    @GetMapping("/streak")
    public Result<Integer> streak(HttpSession session) {
        return Result.ok(pickService.streak(current(session)));
    }

    @PostMapping("/{id}/eaten")
    public Result<Void> eaten(@PathVariable Long id, HttpSession session) {
        pickService.markEaten(id, current(session));
        return Result.ok();
    }

    @PostMapping("/{id}/feedback")
    public Result<Void> feedback(@PathVariable Long id,
                                 @RequestParam Integer feedback,
                                 HttpSession session) {
        pickService.feedback(id, feedback, current(session));
        return Result.ok();
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
