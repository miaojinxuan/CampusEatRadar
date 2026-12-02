package com.fugs.eat.controller.merchant;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.enums.RoleEnum;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

/**
 * 商家工作台菜品入口：复用后台菜品的查询与校验逻辑，
 * 通过 forward 保留原有实现，只把页面换成商家布局。
 */
@Controller
@RequestMapping("/merchant")
@RequireRole(RoleEnum.STALL)
public class MerchantDishController {

    /** 商家菜品列表；查询参数由 forward 原样带到 /admin/dishes。 */
    @GetMapping("/dishes")
    public String list() {
        return "forward:/admin/dishes";
    }

    @PostMapping("/dish/save")
    public String save() {
        return "forward:/admin/dish/save";
    }

    @PostMapping("/dish/{id}/status")
    public String updateStatus(@PathVariable Long id) {
        return "forward:/admin/dish/" + id + "/status";
    }
}
