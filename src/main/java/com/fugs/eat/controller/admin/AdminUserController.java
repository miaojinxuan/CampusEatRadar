package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.UserStatusDTO;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.service.UserService;
import com.fugs.eat.util.IpUtil;
import com.fugs.eat.vo.AdminUserVO;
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
 * 用户管理（管理员），前缀 /admin/users，类级 @RequireRole(ADMIN)。
 * 支持关键字 / 角色 / 状态筛选；禁用后该用户下次请求即被 LoginInterceptor 踢出。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminUserController {

    @Autowired
    private UserService userService;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/users")
    public String list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "10") int pageSize,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(required = false) String role,
                       @RequestParam(required = false) Integer status,
                       Model model) {
        PageResult<AdminUserVO> page = userService.listUsers(pageNum, pageSize, keyword, role, status);
        model.addAttribute("page", page);
        model.addAttribute("keyword", keyword);
        model.addAttribute("role", role);
        model.addAttribute("status", status);
        return "admin/user";
    }

    /** 启用 / 禁用；不允许管理员禁用自己，状态非法时以 flash 提示。 */
    @PostMapping("/user/{id}/status")
    public String updateStatus(@PathVariable Long id, UserStatusDTO dto,
                               HttpSession session, RedirectAttributes redirectAttributes) {
        LoginUserVO current = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        try {
            userService.updateStatus(current == null ? null : current.getId(), id, dto.getStatus());
            redirectAttributes.addFlashAttribute("message", "用户状态已更新");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    /** 审核通过商家入驻：待审核 STALL 账号改为启用。 */
    @PostMapping("/user/{id}/approve")
    public String approve(@PathVariable Long id,
                          HttpSession session,
                          HttpServletRequest request,
                          RedirectAttributes redirectAttributes) {
        LoginUserVO current = current(session);
        try {
            userService.approveStall(current == null ? null : current.getId(), id);
            operationLogService.record("用户", "STALL_APPROVE", id,
                    "审核通过商家入驻", current, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("message", "已通过审核，商家可登录上传店铺");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    /** 驳回商家入驻：改为已驳回，原因只写审计日志。 */
    @PostMapping("/user/{id}/reject")
    public String reject(@PathVariable Long id,
                         @RequestParam(required = false) String reason,
                         HttpSession session,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        LoginUserVO current = current(session);
        try {
            userService.rejectStall(current == null ? null : current.getId(), id, reason);
            String detail = "驳回商家入驻";
            if (reason != null && !reason.trim().isEmpty()) {
                String trimmed = reason.trim();
                detail += " 原因：" + (trimmed.length() > 200 ? trimmed.substring(0, 200) : trimmed);
            }
            operationLogService.record("用户", "STALL_REJECT", id,
                    detail, current, IpUtil.getClientIp(request));
            redirectAttributes.addFlashAttribute("message", "已驳回该入驻申请");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/users";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
