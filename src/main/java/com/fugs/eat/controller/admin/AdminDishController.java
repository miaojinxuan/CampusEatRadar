package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.DishStatusEnum;
import com.fugs.eat.common.enums.MealTypeEnum;
import com.fugs.eat.common.enums.MeatTypeEnum;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.enums.SpicyLevelEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.dto.DishSaveDTO;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.DishDetailVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.StallOptionVO;
import com.fugs.eat.vo.TagVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

/**
 * 后台菜品管理（管理员 / 档口），前缀 /admin/dishes，返回 JSP 视图。
 *
 * <p>类级 @RequireRole(ADMIN, STALL)：STALL 登录后只能看到并操作本档口菜品，
 * 越权由 Service 抛 FORBIDDEN，这里转 403 响应。</p>
 */
@Controller
@RequestMapping("/admin")
@RequireRole({RoleEnum.ADMIN, RoleEnum.STALL})
public class AdminDishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private TagService tagService;

    /** editId 非空时进入编辑态并回填表单，否则为新增。 */
    @GetMapping("/dishes")
    public String list(DishQueryDTO query,
                       @RequestParam(required = false) Long editId,
                       HttpSession session,
                       Model model,
                       HttpServletResponse response) throws Exception {
        try {
            return render(query, editId, null, current(session), model);
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.FORBIDDEN.getCode()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "error/404";
        }
    }

    /** 保存后回到列表；权限不足 403，其余业务错误回填原表单。 */
    @PostMapping("/dish/save")
    public String save(DishSaveDTO dto, HttpSession session, Model model,
                       HttpServletResponse response) throws Exception {
        LoginUserVO operator = current(session);
        try {
            Long id = dishService.save(dto, operator);
            model.addAttribute("message", "菜品已保存");
            return render(new DishQueryDTO(), id, null, operator, model);
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.FORBIDDEN.getCode()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            model.addAttribute("error", e.getMessage());
            return render(new DishQueryDTO(), dto.getId(), dto, operator, model);
        }
    }

    /** 上架 / 下架；权限不足 403，其余错误重定向回列表并提示。 */
    @PostMapping("/dish/{id}/status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam Integer status,
                               HttpSession session,
                               RedirectAttributes redirectAttributes,
                               HttpServletResponse response) throws Exception {
        LoginUserVO operator = current(session);
        boolean stall = isStall(operator);
        try {
            dishService.updateStatus(id, status, operator);
            redirectAttributes.addFlashAttribute("message", "菜品状态已更新");
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.FORBIDDEN.getCode()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return stall ? "redirect:/merchant/dishes" : "redirect:/admin/dishes";
    }

    private String render(DishQueryDTO query, Long editId, DishSaveDTO form,
                          LoginUserVO operator, Model model) {
        boolean stall = isStall(operator);

        query.setVisibleOnly(false);
        query.setPageSize(10);
        if (stall) {
            // 商家尚未上传店铺时，先去店铺页；不在这里退化成“看全部”
            if (operator.getStallId() == null) {
                return "redirect:/merchant/stall";
            }
            query.setStallId(operator.getStallId());
            query.setCanteenId(null);
        }

        PageResult<DishCardVO> page = dishService.list(query);
        List<StallOptionVO> stalls = dishService.listStalls(null);
        List<Canteen> canteens = dishService.listCanteens();
        if (stall) {
            StallOptionVO own = null;
            for (StallOptionVO option : stalls) {
                if (option.getId().equals(operator.getStallId())) {
                    own = option;
                    break;
                }
            }
            if (own == null) {
                return "redirect:/merchant/stall";
            }
            stalls = new ArrayList<>();
            stalls.add(own);

            // 食堂筛选锁定为档口所属食堂，避免商家看到其他食堂选项
            List<Canteen> ownCanteens = new ArrayList<>();
            for (Canteen canteen : canteens) {
                if (canteen.getId().equals(own.getCanteenId())) {
                    ownCanteens.add(canteen);
                    break;
                }
            }
            canteens = ownCanteens;
        }

        model.addAttribute("page", page);
        model.addAttribute("query", query);
        model.addAttribute("canteens", canteens);
        model.addAttribute("stalls", stalls);
        model.addAttribute("mealTypes", MealTypeEnum.values());
        model.addAttribute("meatTypes", MeatTypeEnum.values());
        model.addAttribute("spicyLevels", SpicyLevelEnum.values());
        model.addAttribute("dishStatuses", DishStatusEnum.values());
        model.addAttribute("roleTags", tagService.listEnabled(BuddyConstants.TAG_SCOPE_DISH_ROLE));
        model.addAttribute("isStall", stall);
        // 管理员与商家都展示状态分栏；商家计数自动限定本店
        model.addAttribute("dishCountAll", countDishes(operator, null));
        model.addAttribute("dishCountOn", countDishes(operator, 1));
        model.addAttribute("dishCountSoldOut", countDishes(operator, 2));
        model.addAttribute("dishCountOff", countDishes(operator, 0));
        model.addAttribute("dishBase", stall ? "/merchant" : "/admin");

        if (form == null) {
            if (editId != null) {
                form = toForm(dishService.detailForEdit(editId, operator));
            } else {
                form = new DishSaveDTO();
                form.setMealType(MealTypeEnum.LUNCH.getCode());
                form.setMeatType(MeatTypeEnum.MIXED.getCode());
                form.setSpicyLevel(SpicyLevelEnum.NONE.getCode());
                form.setStatus(DishStatusEnum.ON.getCode());
                if (stall) {
                    form.setStallId(operator.getStallId());
                }
            }
        }
        model.addAttribute("form", form);
        // 商家使用独立工作台视图，管理员继续使用后台视图
        return stall ? "merchant/dish" : "admin/dish";
    }

    /** 商家菜品页状态分栏计数。 */
    private int countDishes(LoginUserVO operator, Integer status) {
        DishQueryDTO query = new DishQueryDTO();
        query.setVisibleOnly(false);
        query.setPageSize(1);
        query.setStallId(operator.getStallId());
        query.setStatus(status);
        return (int) dishService.list(query).getTotal();
    }

    private DishSaveDTO toForm(DishDetailVO detail) {
        DishSaveDTO dto = new DishSaveDTO();
        dto.setId(detail.getId());
        dto.setStallId(detail.getStallId());
        dto.setName(detail.getName());
        dto.setPrice(detail.getPrice());
        dto.setMealType(detail.getMealType());
        dto.setMeatType(detail.getMeatType());
        dto.setSpicyLevel(detail.getSpicyLevel());
        dto.setKcalMin(detail.getKcalMin());
        dto.setKcalMax(detail.getKcalMax());
        dto.setAllergen(detail.getAllergen());
        dto.setImageUrl(detail.getImageUrl());
        dto.setDescription(detail.getDescription());
        dto.setStatus(detail.getStatus());
        for (TagVO tag : tagService.tagsOf(BuddyConstants.TARGET_TYPE_DISH, detail.getId())) {
            if (tag.getScope() != null && tag.getScope() == BuddyConstants.TAG_SCOPE_DISH_ROLE) {
                dto.setRoleTagId(tag.getId());
                break;
            }
        }
        return dto;
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }

    private boolean isStall(LoginUserVO operator) {
        return operator != null && RoleEnum.STALL.name().equals(operator.getRole());
    }
}
