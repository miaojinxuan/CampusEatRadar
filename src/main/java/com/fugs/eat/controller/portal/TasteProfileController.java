package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.TasteProfileVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;

/**
 * 公开画像页与画像隐私开关（页面请求）。
 */
@Controller
public class TasteProfileController {

    @Autowired
    private TasteProfileService tasteProfileService;

    /** 公开画像页：本人始终可见；他人 hidden=1 时只显示“未公开”。 */
    @GetMapping("/profile/{userId}")
    public String profile(@PathVariable Long userId, HttpSession session, Model model) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (loginUser == null) {
            return "redirect:/login";
        }
        TasteProfileVO taste = tasteProfileService.getProfile(userId, loginUser.getId());
        model.addAttribute("taste", taste);
        return "portal/profile/taste";
    }

    @PostMapping("/user/taste/privacy")
    public String privacy(@RequestParam Integer hidden, HttpSession session) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (loginUser == null) {
            return "redirect:/login";
        }
        tasteProfileService.updateHidden(loginUser.getId(), hidden == null ? 0 : hidden);
        return "redirect:/profile/" + loginUser.getId();
    }
}
