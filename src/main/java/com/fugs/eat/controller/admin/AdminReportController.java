package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.service.DashboardService;
import com.fugs.eat.service.ReportService;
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
 * 举报 / 申诉队列（管理员），前缀 /admin/reports，类级 @RequireRole(ADMIN)。
 * tab 切换两套队列；处理动作会联动评价的折叠 / 删除 / 恢复，并通知相关作者。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminReportController {

    @Autowired
    private ReportService reportService;

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/reports")
    public String list(@RequestParam(defaultValue = "report") String tab,
                       @RequestParam(defaultValue = "0") Integer status,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        boolean appeal = "appeal".equals(tab);
        if (appeal) {
            model.addAttribute("page", reportService.appeals(status, pageNum, 10));
        } else {
            model.addAttribute("page", reportService.reports(status, pageNum, 10));
        }
        model.addAttribute("tab", appeal ? "appeal" : "report");
        model.addAttribute("status", status);
        model.addAttribute("dashboard", dashboardService.kpi());
        return "admin/report";
    }

    /** action：fold 折叠评价、delete 删除评价（触发评分重算）、reject 驳回举报。 */
    @PostMapping("/report/{id}/handle")
    public String handleReport(@PathVariable Long id,
                               @RequestParam String action,
                               HttpSession session,
                               HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        try {
            reportService.handleReport(id, action, current(session), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("message", "举报已处理");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reports?tab=report&status=0";
    }

    /** action：approve 恢复被处理的评价、reject 驳回申诉。 */
    @PostMapping("/appeal/{id}/handle")
    public String handleAppeal(@PathVariable Long id,
                               @RequestParam String action,
                               HttpSession session,
                               HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        try {
            reportService.handleAppeal(id, action, current(session), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("message", "申诉已处理");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reports?tab=appeal&status=0";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
