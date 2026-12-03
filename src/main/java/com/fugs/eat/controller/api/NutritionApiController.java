package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.MealLogDTO;
import com.fugs.eat.service.MealLogService;
import com.fugs.eat.vo.DailyNutritionVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.WeekNutritionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;

/**
 * 饮食营养 JSON 接口（需登录），前缀 /api/nutrition。
 * 只操作当前登录用户数据；未登录由 LoginInterceptor 返回 401 JSON。
 */
@RestController
@RequestMapping("/api/nutrition")
public class NutritionApiController {

    @Autowired
    private MealLogService mealLogService;

    @GetMapping("/day")
    public Result<DailyNutritionVO> day(@RequestParam(required = false) String date, HttpSession session) {
        return Result.ok(mealLogService.day(current(session).getId(), date));
    }

    @GetMapping("/week")
    public Result<WeekNutritionVO> week(@RequestParam(required = false) String date, HttpSession session) {
        return Result.ok(mealLogService.week(current(session).getId(), date));
    }

    /** 记一餐：clientId 幂等 + 每日限流，返回最新日汇总供页面直接刷新。 */
    @PostMapping("/log")
    public Result<DailyNutritionVO> log(@RequestBody MealLogDTO dto, HttpSession session) {
        return Result.ok(mealLogService.log(dto, current(session).getId()));
    }

    @PostMapping("/log/{id}/delete")
    public Result<DailyNutritionVO> delete(@PathVariable Long id, HttpSession session) {
        return Result.ok(mealLogService.delete(id, current(session).getId()));
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
