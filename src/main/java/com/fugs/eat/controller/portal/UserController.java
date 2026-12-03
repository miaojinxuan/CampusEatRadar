package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.service.FavoriteService;
import com.fugs.eat.service.PickService;
import com.fugs.eat.service.ReviewService;
import com.fugs.eat.service.TasteProfileService;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.service.UserService;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.UserCenterVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 个人中心（学生），GET /user/center，返回 JSP 视图。
 * 需登录：未登录由 LoginInterceptor 302 到 /login，方法内另有兜底。
 * 单次请求聚合资料、收藏、最近评价、今日食签与站内信。
 */
@Controller
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private FavoriteService favoriteService;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private PickService pickService;

    @Autowired
    private UserNoticeService userNoticeService;

    @Autowired
    private TasteProfileService tasteProfileService;

    @GetMapping("/user/center")
    public String center(HttpSession session, Model model) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (loginUser == null) {
            return "redirect:/login";
        }
        UserCenterVO user = userService.getCenter(loginUser.getId());
        // 一次请求聚合：收藏列表 + 最近评价 + 今日食签，不额外发起 3 次页面请求
        user.setFavorites(favoriteService.list(loginUser.getId()));
        user.setRecentReviews(reviewService.mine(loginUser.getId(), 1, 3).getList());
        user.setTodayPick(pickService.today(loginUser));
        user.setNotices(userNoticeService.latest(loginUser.getId(), 5));
        user.setUnreadNoticeCount(userNoticeService.unread(loginUser.getId()));
        model.addAttribute("user", user);
        // M14 干饭画像：无快照时同步重算，个人中心始终看到最新人格与雷达
        model.addAttribute("taste", tasteProfileService.getProfile(loginUser.getId(), loginUser.getId()));
        return "portal/user/center";
    }

    /**
     * 独立收藏页：按收藏时间倒序分页，每个食堂一组，下架菜品也保留展示。
     */
    @GetMapping("/user/favorites")
    public String favorites(@RequestParam(defaultValue = "1") int pageNum,
                            HttpSession session, Model model) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (loginUser == null) {
            return "redirect:/login";
        }
        PageResult<DishCardVO> page = favoriteService.page(loginUser.getId(), pageNum);
        Map<String, List<DishCardVO>> groups = new LinkedHashMap<>();
        for (DishCardVO dish : page.getList()) {
            String key = dish.getCanteenName() == null ? "其他" : dish.getCanteenName();
            groups.computeIfAbsent(key, k -> new ArrayList<>()).add(dish);
        }
        model.addAttribute("page", page);
        model.addAttribute("groups", groups);
        model.addAttribute("favoriteCount", favoriteService.count(loginUser.getId()));
        return "portal/user/favorites";
    }
}
