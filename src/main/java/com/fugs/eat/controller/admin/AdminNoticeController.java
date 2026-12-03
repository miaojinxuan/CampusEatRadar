package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.entity.SysNotice;
import com.fugs.eat.service.NoticeService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.NoticeVO;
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
 * 公告管理（管理员），前缀 /admin/notices，类级 @RequireRole(ADMIN)。
 * 新增、编辑、发布 / 下线、删除均为表单提交后重定向回列表，写操作带操作日志。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminNoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 公告列表。status 为可选筛选：0 已下线、1 已发布；
     * 同时回传三类计数，供页面顶部 tabs 展示，避免前端再算一遍。
     */
    @GetMapping("/notices")
    public String list(@RequestParam(required = false) Integer editId,
                       @RequestParam(required = false) Integer status,
                       Model model) {
        SysNotice form;
        if (editId != null) {
            form = noticeService.get(editId);
        } else {
            form = new SysNotice();
            form.setType(1);
            form.setStatus(1);
        }

        List<NoticeVO> all = noticeService.list();
        int published = 0;
        for (NoticeVO notice : all) {
            if (notice.getStatus() != null && notice.getStatus() == 1) {
                published++;
            }
        }
        List<NoticeVO> notices;
        if (status != null && (status == 0 || status == 1)) {
            notices = new ArrayList<>();
            for (NoticeVO notice : all) {
                if (status.equals(notice.getStatus())) {
                    notices.add(notice);
                }
            }
        } else {
            status = null;
            notices = all;
        }

        model.addAttribute("form", form);
        model.addAttribute("notices", notices);
        model.addAttribute("status", status);
        model.addAttribute("totalCount", all.size());
        model.addAttribute("publishedCount", published);
        model.addAttribute("offlineCount", all.size() - published);
        model.addAttribute("noticeTypes", new String[]{"公告", "新档口", "今日特价"});
        return "admin/notice";
    }

    @PostMapping("/notice/save")
    public String save(SysNotice notice, HttpSession session,
                       HttpServletRequest request, RedirectAttributes redirectAttributes) {
        try {
            noticeService.save(notice, current(session), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("message", "公告已保存");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/notices";
    }

    @PostMapping("/notice/{id}/status")
    public String updateStatus(@PathVariable Integer id,
                               @RequestParam Integer status,
                               HttpSession session,
                               HttpServletRequest request,
                               RedirectAttributes redirectAttributes) {
        try {
            noticeService.updateStatus(id, status, current(session), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("message", "公告状态已更新");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/notices";
    }

    @PostMapping("/notice/{id}/delete")
    public String delete(@PathVariable Integer id,
                         HttpSession session,
                         HttpServletRequest request,
                         RedirectAttributes redirectAttributes) {
        try {
            noticeService.delete(id, current(session), request.getRemoteAddr());
            redirectAttributes.addFlashAttribute("message", "公告已删除");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/notices";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
