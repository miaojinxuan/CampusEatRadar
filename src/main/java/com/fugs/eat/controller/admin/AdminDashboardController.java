package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.service.DashboardService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.service.StatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 后台看板（管理员），前缀 /admin，类级 @RequireRole(ADMIN)。
 * 只读聚合 KPI、待审红点、摇一摇 Top 与最近操作日志，返回 JSP。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminDashboardController {

    @Autowired
    private DashboardService dashboardService;

    @Autowired
    private StatService statService;

    @Autowired
    private OperationLogService operationLogService;

    /** /admin 无尾斜杠时统一跳到看板页。 */
    @GetMapping("")
    public String index() {
        return "redirect:/admin/dashboard";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("dashboard", dashboardService.kpi());
        model.addAttribute("topDishes", statService.pickTop(10));
        model.addAttribute("recentLogs", operationLogService.recent(10));
        return "admin/dashboard";
    }
}
