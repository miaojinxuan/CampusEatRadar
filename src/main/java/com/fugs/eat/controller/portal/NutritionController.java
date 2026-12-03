package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.NutritionProfileDTO;
import com.fugs.eat.service.MealLogService;
import com.fugs.eat.service.NutritionProfileService;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

/**
 * 前台饮食营养页面（需登录）：今日摄入、周趋势、身体档案。
 * <p>
 * 日记与档案只读取当前 Session 用户，不接受 userId 参数；
 * 未登录由 LoginInterceptor 统一跳登录。
 */
@Controller
public class NutritionController {

    @Autowired
    private MealLogService mealLogService;

    @Autowired
    private NutritionProfileService profileService;

    /** date 可选（yyyy-MM-dd），非法值由 Service 回退今天。 */
    @GetMapping("/nutrition/today")
    public String today(@RequestParam(required = false) String date, HttpSession session, Model model) {
        LoginUserVO user = current(session);
        model.addAttribute("daily", mealLogService.day(user.getId(), date));
        model.addAttribute("profile", profileService.view(user.getId()));
        return "portal/nutrition/today";
    }

    /** 周趋势页只渲染壳，图表数据由 /api/nutrition/week 拉取。 */
    @GetMapping("/nutrition/week")
    public String week(HttpSession session, Model model) {
        LoginUserVO user = current(session);
        model.addAttribute("profile", profileService.view(user.getId()));
        return "portal/nutrition/week";
    }

    @GetMapping("/nutrition/profile")
    public String profile(HttpSession session, Model model) {
        model.addAttribute("profile", profileService.view(current(session).getId()));
        return "portal/nutrition/profile";
    }

    /** 保存后重定向回档案页，成功/失败都用 flash 提示，避免刷新重复提交。 */
    @PostMapping("/nutrition/profile")
    public String saveProfile(NutritionProfileDTO dto, HttpSession session, RedirectAttributes redirect) {
        try {
            profileService.save(dto, current(session).getId());
            redirect.addFlashAttribute("message", "档案已保存，目标热量已更新");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/nutrition/profile";
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
