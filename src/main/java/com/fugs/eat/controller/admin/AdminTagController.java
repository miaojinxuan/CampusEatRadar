package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.dto.TagSaveDTO;
import com.fugs.eat.service.DashboardService;
import com.fugs.eat.service.TagService;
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
 * 后台标签管理（管理员），前缀 /admin/tags，类级 @RequireRole(ADMIN)。
 * <p>
 * 支持新增、改名/启停、合并到目标标签与热门重算；合并会迁移关联后删除源标签。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminTagController {

    @Autowired
    private TagService tagService;

    @Autowired
    private DashboardService dashboardService;

    @GetMapping("/tags")
    public String list(@RequestParam(required = false) Integer status, Model model) {
        model.addAttribute("rows", tagService.adminList(status));
        model.addAttribute("allTags", tagService.listEnabled(null));
        model.addAttribute("status", status);
        model.addAttribute("dashboard", dashboardService.kpi());
        return "admin/tags";
    }

    @PostMapping("/tag/save")
    public String create(TagSaveDTO dto,
                         HttpSession session,
                         HttpServletRequest request,
                         RedirectAttributes redirect) {
        dto.setId(null);
        return save(dto, session, request, redirect);
    }

    @PostMapping("/tag/{id}/save")
    public String update(@PathVariable Long id,
                         TagSaveDTO dto,
                         HttpSession session,
                         HttpServletRequest request,
                         RedirectAttributes redirect) {
        dto.setId(id);
        return save(dto, session, request, redirect);
    }

    @PostMapping("/tag/{id}/merge")
    public String merge(@PathVariable Long id,
                        @RequestParam Long targetId,
                        HttpSession session,
                        HttpServletRequest request,
                        RedirectAttributes redirect) {
        try {
            tagService.merge(id, targetId, current(session), request.getRemoteAddr());
            redirect.addFlashAttribute("message", "已合并到目标标签");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tags";
    }

    @PostMapping("/tag/recalc")
    public String recalc(RedirectAttributes redirect) {
        int count = tagService.recalcHot();
        redirect.addFlashAttribute("message", "已重算 " + count + " 个标签的热门分");
        return "redirect:/admin/tags";
    }

    /** 把历史 dish.tags / review.tags 逗号串重建为标签关联，幂等。 */
    @PostMapping("/tag/rebuild")
    public String rebuild(RedirectAttributes redirect) {
        int count = tagService.rebuildLegacy();
        redirect.addFlashAttribute("message", "已从菜品/评价历史标签重建 " + count + " 条关联");
        return "redirect:/admin/tags";
    }

    private String save(TagSaveDTO dto, HttpSession session,
                        HttpServletRequest request, RedirectAttributes redirect) {
        try {
            tagService.adminSave(dto, current(session), request.getRemoteAddr());
            redirect.addFlashAttribute("message", "标签已保存");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/tags";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
