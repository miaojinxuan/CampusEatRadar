package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.TagApplyDTO;
import com.fugs.eat.service.BuddyService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.TagVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * 搭子圈 JSON 接口（除热门标签外均需登录），前缀 /api。
 * 未登录由 LoginInterceptor 返回 401 JSON。
 */
@RestController
@RequestMapping("/api")
public class BuddyApiController {

    @Autowired
    private BuddyService buddyService;

    @Autowired
    private TagService tagService;

    /** 热门标签，公开。 */
    @GetMapping("/buddy/tags/hot")
    public Result<List<TagVO>> hotTags(@RequestParam(defaultValue = "10") int limit) {
        return Result.ok(tagService.hot(limit));
    }

    @PostMapping("/buddy/{id}/apply")
    public Result<Void> apply(@PathVariable Long id,
                              @RequestParam(required = false) String message,
                              HttpSession session) {
        buddyService.apply(id, message, current(session));
        return Result.ok();
    }

    @PostMapping("/buddy/{id}/apply/{applyId}/audit")
    public Result<Void> audit(@PathVariable Long id,
                              @PathVariable Long applyId,
                              @RequestParam boolean approve,
                              HttpSession session) {
        buddyService.auditApply(id, applyId, approve, current(session));
        return Result.ok();
    }

    @PostMapping("/buddy/{id}/message")
    public Result<Void> message(@PathVariable Long id,
                                @RequestParam Long toUserId,
                                @RequestParam String content,
                                HttpSession session) {
        buddyService.sendMessage(id, toUserId, content, current(session));
        return Result.ok();
    }

    @PostMapping("/tag/apply")
    public Result<Long> applyTag(TagApplyDTO dto, HttpSession session) {
        return Result.ok(tagService.apply(dto, current(session)));
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
