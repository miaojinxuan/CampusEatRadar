package com.fugs.eat.controller.merchant;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.UserNoticeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * 商家通知中心：分页、未读筛选、单条已读、全部已读。
 * 复用 sys_user_notice，不新增表。
 */
@Controller
@RequestMapping("/merchant")
@RequireRole(RoleEnum.STALL)
public class MerchantNoticeController {

    private static final int PAGE_SIZE = 10;

    @Autowired
    private UserNoticeService userNoticeService;

    @GetMapping("/notices")
    public String list(@RequestParam(defaultValue = "1") int pageNum,
                       @RequestParam(defaultValue = "0") int unread,
                       HttpSession session, Model model) {
        LoginUserVO operator = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        boolean onlyUnread = unread == 1;
        int total = userNoticeService.count(operator.getId(), onlyUnread);
        int totalPages = Math.max(1, (total + PAGE_SIZE - 1) / PAGE_SIZE);
        if (pageNum < 1) {
            pageNum = 1;
        }
        if (pageNum > totalPages) {
            pageNum = totalPages;
        }
        List<UserNoticeVO> notices = userNoticeService.page(operator.getId(), onlyUnread,
                (pageNum - 1) * PAGE_SIZE, PAGE_SIZE);

        model.addAttribute("notices", notices);
        model.addAttribute("total", total);
        model.addAttribute("totalPages", totalPages);
        model.addAttribute("pageNum", pageNum);
        model.addAttribute("onlyUnread", onlyUnread);
        model.addAttribute("unreadCount", userNoticeService.unread(operator.getId()));
        return "merchant/notices";
    }

    @PostMapping("/notices/{id}/read")
    public String markRead(@PathVariable Long id,
                           @RequestParam(defaultValue = "1") int pageNum,
                           @RequestParam(defaultValue = "0") int unread,
                           HttpSession session,
                           RedirectAttributes redirectAttributes) {
        LoginUserVO operator = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        userNoticeService.markRead(operator.getId(), id);
        redirectAttributes.addFlashAttribute("message", "已标记为已读");
        return "redirect:/merchant/notices?pageNum=" + Math.max(pageNum, 1) + "&unread=" + unread;
    }

    @PostMapping("/notices/read-all")
    public String markAllRead(HttpSession session, RedirectAttributes redirectAttributes) {
        LoginUserVO operator = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        userNoticeService.markAllRead(operator.getId());
        redirectAttributes.addFlashAttribute("message", "已全部标记为已读");
        return "redirect:/merchant/notices";
    }
}
