package com.fugs.eat.controller.merchant;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.DishStatusEnum;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.mapper.CanteenMapper;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.MerchantStallService;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.UserNoticeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpSession;
import java.util.Collections;
import java.util.List;

/**
 * 商家经营概览：只展示店铺状态、菜品数量与通知待办。
 */
@Controller
@RequestMapping("/merchant")
@RequireRole(RoleEnum.STALL)
public class MerchantDashboardController {

    @Autowired
    private MerchantStallService merchantStallService;

    @Autowired
    private CanteenMapper canteenMapper;

    @Autowired
    private DishService dishService;

    @Autowired
    private UserNoticeService userNoticeService;

    @GetMapping({"", "/", "/dashboard"})
    public String dashboard(HttpSession session, Model model) {
        LoginUserVO operator = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        Stall stall = merchantStallService.myStall(operator);
        Canteen canteen = operator.getCanteenId() == null
                ? null : canteenMapper.selectById(operator.getCanteenId());

        int dishTotal = 0;
        int dishOn = 0;
        if (stall != null && stall.getId() != null) {
            dishTotal = countDishes(stall.getId(), null);
            dishOn = countDishes(stall.getId(), DishStatusEnum.ON.getCode());
        }

        List<UserNoticeVO> notices = userNoticeService.latest(operator.getId(), 5);
        int unread = userNoticeService.unread(operator.getId());

        model.addAttribute("stall", stall);
        model.addAttribute("hasStall", stall != null);
        model.addAttribute("canteen", canteen);
        model.addAttribute("dishTotal", dishTotal);
        model.addAttribute("dishOn", dishOn);
        model.addAttribute("unread", unread);
        model.addAttribute("notices", notices == null ? Collections.emptyList() : notices);
        return "merchant/dashboard";
    }

    private int countDishes(Long stallId, Integer status) {
        DishQueryDTO query = new DishQueryDTO();
        query.setVisibleOnly(false);
        query.setPageSize(1);
        query.setStallId(stallId);
        query.setStatus(status);
        return (int) dishService.list(query).getTotal();
    }
}
