package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.UserNoticeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * 站内信 JSON 接口（需登录），前缀 /api/notice：未读数、标记已读、断线补拉。
 * 未登录由 LoginInterceptor 返回 401 JSON，方法内 current() 仅作兜底。
 */
@RestController
@RequestMapping("/api/notice")
public class NoticeApiController {

    @Autowired
    private UserNoticeService userNoticeService;

    @GetMapping("/unread")
    public Result<Integer> unread(HttpSession session) {
        return Result.ok(userNoticeService.unread(current(session).getId()));
    }

    /** id 为空表示全部标为已读，返回剩余未读数。 */
    @PostMapping("/read")
    public Result<Integer> read(@RequestParam(required = false) Long id, HttpSession session) {
        LoginUserVO user = current(session);
        int unread = id == null
                ? userNoticeService.markAllRead(user.getId())
                : userNoticeService.markRead(user.getId(), id);
        return Result.ok(unread);
    }

    /** afterSeq 为客户端已收到的最大 id，断线重连后补齐。 */
    @GetMapping("/pull")
    public Result<List<UserNoticeVO>> pull(@RequestParam(defaultValue = "0") long afterSeq,
                                           @RequestParam(defaultValue = "20") int limit,
                                           HttpSession session) {
        return Result.ok(userNoticeService.pull(current(session).getId(), afterSeq, limit));
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
