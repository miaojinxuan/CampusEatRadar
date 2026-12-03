package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.service.AdminSpotService;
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
 * 校外宝藏审核（管理员），前缀 /admin/spots，类级 @RequireRole(ADMIN)。
 *
 * <p>通过 / 驳回 / 下线 / 合并均写操作日志并向投稿人发站内信；
 * 页面为 JSP，操作完成后重定向回待审列表并带 flash 提示。</p>
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminSpotController {

    @Autowired
    private AdminSpotService adminSpotService;

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/spots")
    public String list(@RequestParam(defaultValue = "0") Integer status,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        model.addAttribute("page", adminSpotService.list(status, pageNum, 10));
        model.addAttribute("status", status);
        model.addAttribute("dashboard", dashboardService.kpi());
        return "admin/spot";
    }

    /** action：approve 通过、reject 驳回（需 2~200 字原因）、offline 下线；失败原因以 flash 回显。 */
    @PostMapping("/spot/{id}/handle")
    public String handle(@PathVariable Long id,
                         @RequestParam String action,
                         @RequestParam(required = false) String rejectReason,
                         HttpSession session,
                         HttpServletRequest request,
                         RedirectAttributes redirect) {
        try {
            adminSpotService.handle(id, action, rejectReason, current(session), request.getRemoteAddr());
            redirect.addFlashAttribute("message", "处理完成");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/spots?status=0";
    }

    /** 合并会把图片与投票复制到 targetId 并删除源记录，属于不可逆操作。 */
    @PostMapping("/spot/{id}/merge")
    public String merge(@PathVariable Long id,
                        @RequestParam Long targetId,
                        HttpSession session,
                        HttpServletRequest request,
                        RedirectAttributes redirect) {
        try {
            adminSpotService.merge(id, targetId, current(session), request.getRemoteAddr());
            redirect.addFlashAttribute("message", "已合并到目标宝藏");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/spots?status=0";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
