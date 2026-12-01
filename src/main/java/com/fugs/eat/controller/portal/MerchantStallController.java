package com.fugs.eat.controller.portal;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.mapper.CanteenMapper;
import com.fugs.eat.service.MerchantStallService;
import com.fugs.eat.service.StallService;
import com.fugs.eat.util.IpUtil;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

/**
 * 商家自助店铺页：食堂由账号锁定，商家在此上传/修改店铺。
 */
@Controller
@RequestMapping("/merchant")
@RequireRole(RoleEnum.STALL)
public class MerchantStallController {

    @Autowired
    private MerchantStallService merchantStallService;

    @Autowired
    private CanteenMapper canteenMapper;

    @Autowired
    private StallService stallService;

    @GetMapping("/stall")
    public String stallForm(Model model, HttpSession session) {
        LoginUserVO operator = current(session);
        Stall mine = merchantStallService.myStall(operator);
        model.addAttribute("stall", mine == null ? new Stall() : mine);
        model.addAttribute("hasStall", mine != null);
        Canteen canteen = operator.getCanteenId() == null
                ? null : canteenMapper.selectById(operator.getCanteenId());
        model.addAttribute("canteen", canteen);
        model.addAttribute("categories", stallService.categories());
        return "portal/merchant/stall";
    }

    @PostMapping("/stall/save")
    public String save(Stall form, HttpSession session, HttpServletRequest request,
                       RedirectAttributes redirectAttributes) {
        LoginUserVO operator = current(session);
        try {
            Long stallId = merchantStallService.saveMyStall(operator, form, IpUtil.getClientIp(request));
            // 同步会话里的 stallId，避免本次登录内继续被判为“未上传店铺”
            operator.setStallId(stallId);
            session.setAttribute(SessionKey.LOGIN_USER, operator);
            redirectAttributes.addFlashAttribute("message", "店铺已保存，请等待管理员审核上线");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/merchant/stall";
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
