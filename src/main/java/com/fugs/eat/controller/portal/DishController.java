package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.MealTypeEnum;
import com.fugs.eat.common.enums.MeatTypeEnum;
import com.fugs.eat.common.enums.SpicyLevelEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.service.DishNutritionService;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.FavoriteService;
import com.fugs.eat.service.ReviewService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.DishDetailVO;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/**
 * 前台菜品浏览（学生 / 游客），/dishes 与 /dish/{id} 均已免登录，只读。
 * 列表强制只看在售；详情不存在或不可见时返回 404 视图。
 */
@Controller
public class DishController {

    @Autowired
    private DishService dishService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private DishNutritionService dishNutritionService;

    @Autowired
    private TagService tagService;

    @GetMapping("/dishes")
    public String list(DishQueryDTO query, Model model, HttpSession session) {
        // 前台永远只看在售（含售罄），不受请求参数控制
        query.setVisibleOnly(true);
        query.setStatus(null);
        query.setPageSize(12);

        PageResult<DishCardVO> page = dishService.list(query);

        // 已登录时一次 IN 查询回填收藏状态，避免逐条 isFavorited 造成 N+1
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (loginUser != null && !page.getList().isEmpty()) {
            List<Long> dishIds = new ArrayList<>(page.getList().size());
            for (DishCardVO dish : page.getList()) {
                dishIds.add(dish.getId());
            }
            Set<Long> favoritedIds = favoriteService.favoritedIds(loginUser.getId(), dishIds);
            for (DishCardVO dish : page.getList()) {
                dish.setFavorited(favoritedIds.contains(dish.getId()));
            }
        }

        model.addAttribute("page", page);
        model.addAttribute("query", query);
        model.addAttribute("canteens", dishService.listCanteens());
        model.addAttribute("stalls", dishService.listStalls(null));
        model.addAttribute("mealTypes", MealTypeEnum.values());
        model.addAttribute("meatTypes", MeatTypeEnum.values());
        model.addAttribute("spicyLevels", SpicyLevelEnum.values());
        model.addAttribute("allTags", tagService.listEnabled(null));
        return "portal/dish/list";
    }

    /** 未登录也可见；favorited 仅在已登录时计算，未登录按未收藏处理。 */
    @GetMapping("/dish/{id}")
    public String detail(@PathVariable Long id, Model model,
                         HttpServletResponse response, HttpSession session) {
        DishDetailVO dish;
        try {
            dish = dishService.detail(id);
        } catch (BusinessException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "error/404";
        }
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        model.addAttribute("dish", dish);
        model.addAttribute("reviews", reviewService.listApproved(id));
        model.addAttribute("favorited", loginUser != null
                && favoriteService.isFavorited(id, loginUser.getId()));
        // M12：营养卡与一键记餐；未录入时 nutritionId 为空，页面显示“待补录”
        model.addAttribute("nutrition", dishNutritionService.byDishId(id));
        // M13：菜品标签、相似菜品与「找饭搭子」入口
        model.addAttribute("dishTags", tagService.tagsOf(BuddyConstants.TARGET_TYPE_DISH, id));
        model.addAttribute("similar", dishService.similar(id, 4));
        return "portal/dish/detail";
    }
}
