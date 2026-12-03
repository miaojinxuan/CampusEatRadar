package com.fugs.eat.controller.portal;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.ReplyDTO;
import com.fugs.eat.dto.ReviewSubmitDTO;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.ReviewService;
import com.fugs.eat.util.IpUtil;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.ReviewVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 前台评价（学生 / 商家），以 JSP 为主，含少量 JSON 接口。
 *
 * <p>登录校验由 LoginInterceptor 统一处理：页面 302 到 /login，/api/** 返回 401 JSON。
 * 提交后进入待审；删除后 5 秒内可撤销；回复仅限本档口商家或管理员。</p>
 */
@Controller
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private DishService dishService;

    @GetMapping("/review/new")
    public String form(@RequestParam Long dishId, Model model, HttpServletResponse response) {
        try {
            model.addAttribute("dish", dishService.detail(dishId));
        } catch (BusinessException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "error/404";
        }
        ReviewSubmitDTO form = new ReviewSubmitDTO();
        form.setDishId(dishId);
        form.setScoreOverall(5);
        model.addAttribute("form", form);
        return "portal/review/edit";
    }

    @PostMapping("/review")
    public String submit(ReviewSubmitDTO dto,
                         HttpSession session,
                         HttpServletRequest request,
                         Model model,
                         RedirectAttributes redirectAttributes) {
        LoginUserVO user = current(session);
        try {
            reviewService.submit(dto, user, IpUtil.getClientIp(request), request.getHeader("User-Agent"));
            redirectAttributes.addFlashAttribute("message", "评价已提交，审核结果会显示在“我的评价”。");
            return "redirect:/review/mine";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("form", dto);
            try {
                model.addAttribute("dish", dishService.detail(dto.getDishId()));
                return "portal/review/edit";
            } catch (BusinessException ignored) {
                redirectAttributes.addFlashAttribute("error", e.getMessage());
                return "redirect:/dishes";
            }
        }
    }

    @GetMapping("/review/mine")
    public String mine(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       HttpSession session,
                       Model model) {
        LoginUserVO user = current(session);
        PageResult<ReviewVO> page = reviewService.mine(user.getId(), pageNum, pageSize);
        model.addAttribute("page", page);
        return "portal/review/mine";
    }

    /** 软删除，5 秒内可撤销；非本人操作返回 403。 */
    @PostMapping("/review/{id}/delete")
    public String delete(@PathVariable Long id,
                         HttpSession session,
                         RedirectAttributes redirectAttributes,
                         HttpServletResponse response) throws Exception {
        try {
            reviewService.delete(id, current(session));
            redirectAttributes.addFlashAttribute("message", "评价已删除，5 秒内可以撤销。");
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.FORBIDDEN.getCode()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/review/mine";
    }

    @PostMapping("/review/{id}/restore")
    public String restore(@PathVariable Long id,
                          HttpSession session,
                          RedirectAttributes redirectAttributes,
                          HttpServletResponse response) throws Exception {
        try {
            reviewService.restore(id, current(session));
            redirectAttributes.addFlashAttribute("message", "已撤销删除。");
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.FORBIDDEN.getCode()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/review/mine";
    }

    /** 被自动驳回的评价可申诉一次，进入人工复审。 */
    @PostMapping("/review/{id}/appeal")
    public String appeal(@PathVariable Long id,
                         @RequestParam String reason,
                         HttpSession session,
                         RedirectAttributes redirectAttributes,
                         HttpServletResponse response) throws Exception {
        try {
            reviewService.appeal(id, reason, current(session));
            redirectAttributes.addFlashAttribute("message", "申诉已提交，管理员会尽快复审。");
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.FORBIDDEN.getCode()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/review/mine";
    }

    @PostMapping("/api/review/{id}/useful")
    @ResponseBody
    public Result<Integer> useful(@PathVariable Long id, HttpSession session) {
        return Result.ok(reviewService.markUseful(id, current(session)));
    }

    /** 仅 STALL / ADMIN 可回复，STALL 只能回本档口评价；成功后跳到评价所属菜品页。 */
    @PostMapping("/review/{id}/reply")
    @RequireRole({RoleEnum.STALL, RoleEnum.ADMIN})
    public String reply(@PathVariable Long id,
                        ReplyDTO dto,
                        @RequestParam(required = false) Long dishId,
                        HttpSession session,
                        RedirectAttributes redirectAttributes,
                        HttpServletResponse response) throws Exception {
        try {
            Long targetDish = reviewService.reply(id, dto, current(session));
            redirectAttributes.addFlashAttribute("message", "回复已发布。");
            return "redirect:/dish/" + targetDish;
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.FORBIDDEN.getCode()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return dishId == null ? "redirect:/dishes" : "redirect:/dish/" + dishId;
        }
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
