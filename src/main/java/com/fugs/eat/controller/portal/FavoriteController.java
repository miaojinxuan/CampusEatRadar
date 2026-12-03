package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.service.FavoriteService;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

/**
 * 收藏 JSON 接口（需登录），前缀 /api/fav：POST 收藏 / DELETE 取消，均幂等，
 * 返回最新收藏状态；未登录由 LoginInterceptor 返回 401 JSON。
 */
@RestController
@RequestMapping("/api/fav")
public class FavoriteController {

    @Autowired
    private FavoriteService favoriteService;

    @PostMapping("/{dishId}")
    public Result<Boolean> add(@PathVariable Long dishId, HttpSession session) {
        return Result.ok(favoriteService.add(dishId, current(session)));
    }

    @DeleteMapping("/{dishId}")
    public Result<Boolean> remove(@PathVariable Long dishId, HttpSession session) {
        return Result.ok(favoriteService.remove(dishId, current(session)));
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
