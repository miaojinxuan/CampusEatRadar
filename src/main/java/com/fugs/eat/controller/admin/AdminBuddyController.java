package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.service.BuddyService;
import com.fugs.eat.service.DashboardService;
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
 * 后台搭子审核（管理员），前缀 /admin/buddy，类级 @RequireRole(ADMIN)。
 * <p>
 * 通过 / 驳回 / 下线均写操作日志并向发起人发站内信；页面重定向回待审列表。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminBuddyController {

    @Autowired
    private BuddyService buddyService;

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/buddy")
    public String list(@RequestParam(required = false) Integer status,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        model.addAttribute("page", buddyService.adminList(status, pageNum, 10));
        model.addAttribute("status", status);
        model.addAttribute("dashboard", dashboardService.kpi());
        return "admin/buddy";
    }

    /** action：approve 通过、reject 驳回（需 2~100 字原因）、offline 下线。 */
    @PostMapping("/buddy/{id}/audit")
    public String audit(@PathVariable Long id,
                        @RequestParam String action,
                        @RequestParam(required = false) String reason,
                        HttpSession session,
                        HttpServletRequest request,
                        RedirectAttributes redirect) {
        try {
            buddyService.adminAudit(id, action, reason, current(session), request.getRemoteAddr());
            redirect.addFlashAttribute("message", "处理完成");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/buddy?status=0";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
