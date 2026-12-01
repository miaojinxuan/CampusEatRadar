package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.UserStatusDTO;
import com.fugs.eat.service.UserService;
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

import javax.servlet.http.HttpSession;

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
}
