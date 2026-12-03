package com.fugs.eat.controller.portal;

import com.fugs.eat.common.enums.MealTypeEnum;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.PickService;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import jakarta.servlet.http.HttpSession;
import java.time.LocalTime;
import java.util.Arrays;

/**
 * 摇一摇页面（学生），GET /pick，需登录；接口在 /api/pick/**。
 * 页面只负责首屏数据：食堂、默认餐段、今日食签与连续天数。
 */
@Controller
public class PickController {

    @Autowired
    private PickService pickService;

    @Autowired
    private DishService dishService;

    @GetMapping("/pick")
    public String page(HttpSession session, Model model) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        model.addAttribute("canteens", dishService.listCanteens());
        model.addAttribute("mealTypeOptions", Arrays.asList(
                MealTypeEnum.BREAKFAST, MealTypeEnum.LUNCH, MealTypeEnum.DINNER, MealTypeEnum.NIGHT));
        model.addAttribute("defaultMealType",
                MealTypeEnum.guessByHour(LocalTime.now().getHour()).getCode());
        model.addAttribute("today", pickService.today(user));
        model.addAttribute("streak", pickService.streak(user));
        return "portal/pick/index";
    }
}
