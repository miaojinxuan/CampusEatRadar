package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.service.FoodSpotService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.SpotVO;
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
 * 校外宝藏 JSON 接口，前缀 /api/spot。
 *
 * <p>/search 公开（已在 spring-mvc.xml 免登录），供投稿前查重；
 * /vote 需登录，未登录时 LoginInterceptor 对 /api/** 返回 401 JSON，
 * 方法内 current() 仅作兜底。</p>
 */
@RestController
@RequestMapping("/api/spot")
public class SpotApiController {

    @Autowired
    private FoodSpotService foodSpotService;

    /** 公开：投稿前查重。 */
    @GetMapping("/search")
    public Result<List<SpotVO>> search(@RequestParam(defaultValue = "") String keyword) {
        return Result.ok(foodSpotService.search(keyword, 5));
    }

    /** 登录：想去/吃过，type 为投票类型（默认 1），返回投票后的最新计数。 */
    @PostMapping("/{id}/vote")
    public Result<SpotVO> vote(@PathVariable Long id,
                               @RequestParam(defaultValue = "1") int type,
                               HttpSession session) {
        return Result.ok(foodSpotService.vote(id, type, current(session)));
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
