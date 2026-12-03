package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.service.StallService;
import com.fugs.eat.vo.AdminStallVO;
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
import java.util.ArrayList;
import java.util.List;

/**
 * 档口管理（管理员），前缀 /admin/stalls。
 * 列表筛选与编辑态共用一个页面，写操作表单提交后重定向回列表。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminStallController {

    @Autowired
    private StallService stallService;

    @GetMapping("/stalls")
    public String list(@RequestParam(required = false) Long editId,
                       @RequestParam(required = false) Integer canteenId,
                       @RequestParam(required = false) Integer status,
                       @RequestParam(required = false) String keyword,
                       Model model) {
        if (status != null && status != 0 && status != 1) {
            status = null;
        }

        Stall form = null;
        if (editId != null) {
            form = stallService.get(editId);
        }
        if (form == null) {
            form = new Stall();
            form.setStatus(1);
            form.setSort(0);
            form.setCanteenId(canteenId);
        }

        List<AdminStallVO> all = stallService.list(keyword, canteenId, null);
        int enabled = 0;
        for (AdminStallVO row : all) {
            if (row.getStatus() != null && row.getStatus() == 1) {
                enabled++;
            }
        }
        List<AdminStallVO> stalls;
        if (status == null) {
            stalls = all;
        } else {
            stalls = new ArrayList<>();
            for (AdminStallVO row : all) {
                if (status.equals(row.getStatus())) {
                    stalls.add(row);
                }
            }
        }

        model.addAttribute("form", form);
        model.addAttribute("stalls", stalls);
        model.addAttribute("canteens", stallService.canteens());
        model.addAttribute("categories", stallService.categories());
        model.addAttribute("managers", stallService.managerCandidates(editId));
        model.addAttribute("keyword", keyword);
        model.addAttribute("canteenId", canteenId);
        model.addAttribute("status", status);
        model.addAttribute("totalCount", all.size());
        model.addAttribute("enabledCount", enabled);
        model.addAttribute("disabledCount", all.size() - enabled);
        return "admin/stall";
    }

    @PostMapping("/stall/save")
    public String save(Stall stall, HttpSession session, HttpServletRequest request,
                       RedirectAttributes redirectAttributes) {
        try {
            stallService.save(stall, current(session), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("message", "档口已保存");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/stalls";
    }

    @PostMapping("/stall/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam Integer status,
                               HttpSession session,
                               HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        try {
            stallService.updateStatus(id, status, current(session), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("message", "档口状态已更新");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/stalls";
    }

    @PostMapping("/stall/{id}/manager")
    public String bindManager(@PathVariable Long id,
                              @RequestParam(required = false) Long managerId,
                              HttpSession session,
                              HttpServletRequest request,
                              RedirectAttributes redirectAttributes) {
        try {
            stallService.bindManager(id, managerId, current(session), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("message", "负责人已更新");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/stalls";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
