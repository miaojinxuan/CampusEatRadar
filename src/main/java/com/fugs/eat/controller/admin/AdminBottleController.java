package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.BottleConstants;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.service.BottleService;
import com.fugs.eat.vo.BottleVO;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

/**
 * 后台漂流瓶审核：投瓶、回应、举报三块合在一个页面，待审优先。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminBottleController {

    @Autowired
    private BottleService bottleService;

    @GetMapping("/bottle")
    public String list(@RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        model.addAttribute("page", bottleService.adminList(status, keyword, pageNum, 10));
        model.addAttribute("status", status);
        model.addAttribute("keyword", keyword);
        model.addAttribute("replies", bottleService.pendingReplies());
        model.addAttribute("reports", bottleService.pendingReports());
        model.addAttribute("labels", BottleConstants.STATUS_LABELS);
        return "admin/bottle";
    }

    @PostMapping("/bottle/{id}/audit")
    public String audit(@PathVariable Long id,
                        @RequestParam String action,
                        @RequestParam(required = false) String reason,
                        HttpSession session,
                        HttpServletRequest request,
                        RedirectAttributes redirect) {
        try {
            bottleService.adminAudit(id, action, reason, current(session), request.getRemoteAddr());
            redirect.addFlashAttribute("message", "处理完成");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bottle";
    }

    @PostMapping("/bottle/reply/{id}/audit")
    public String replyAudit(@PathVariable Long id,
                             @RequestParam String action,
                             RedirectAttributes redirect) {
        try {
            bottleService.adminReply(id, action);
            redirect.addFlashAttribute("message", "回应已处理");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bottle";
    }

    @PostMapping("/bottle/report/{id}/handle")
    public String reportHandle(@PathVariable Long id,
                               HttpSession session,
                               HttpServletRequest request,
                               RedirectAttributes redirect) {
        try {
            bottleService.adminReport(id, current(session), request.getRemoteAddr());
            redirect.addFlashAttribute("message", "举报已处理");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/bottle";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
