package com.fugs.eat.controller.api;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.PickDTO;
import com.fugs.eat.service.highlight.ComboRankService;
import com.fugs.eat.service.highlight.FoodPulseService;
import com.fugs.eat.service.highlight.MealCalendarService;
import com.fugs.eat.service.highlight.TasteNeighborService;
import com.fugs.eat.service.highlight.ThreeCardService;
import com.fugs.eat.service.highlight.WishBoardService;
import com.fugs.eat.service.highlight.WrappedService;
import com.fugs.eat.vo.ComboRankVO;
import com.fugs.eat.vo.FoodPulseItemVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.MealCalendarVO;
import com.fugs.eat.vo.TasteNeighborVO;
import com.fugs.eat.vo.ThreeCardVO;
import com.fugs.eat.vo.WishBoardVO;
import com.fugs.eat.vo.WrappedVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpSession;
import java.util.List;

/**
 * M16 亮点功能只读 JSON 接口，前缀 /api/highlight。
 *
 * <p>食潮与组合榜公开；干饭日历只返回当前登录用户本人数据。
 * 所有接口都返回统一 {@code Result<T>}，不写库、不新增页面路由。</p>
 */
@RestController
@RequestMapping("/api/highlight")
public class HighlightApiController {

    @Autowired
    private FoodPulseService foodPulseService;

    @Autowired
    private ComboRankService comboRankService;

    @Autowired
    private MealCalendarService mealCalendarService;

    @Autowired
    private ThreeCardService threeCardService;

    @Autowired
    private WrappedService wrappedService;

    @Autowired
    private TasteNeighborService tasteNeighborService;

    @Autowired
    private WishBoardService wishBoardService;

    /** 首页“此刻食堂”：近 24 小时行为热度前 5。 */
    @GetMapping("/food-pulse")
    public Result<List<FoodPulseItemVO>> foodPulse() {
        return Result.ok(foodPulseService.pulse());
    }

    /** 一餐组合榜：默认近 90 天，出现两次以上才上榜。 */
    @GetMapping("/combos")
    public Result<List<ComboRankVO>> combos(
            @RequestParam(defaultValue = "90") int days,
            @RequestParam(defaultValue = "20") int limit) {
        return Result.ok(comboRankService.rank(days, limit));
    }

    /** 菜品详情“最常搭配”：包含该菜品的 Top 组合。 */
    @GetMapping("/combos/of-dish/{dishId}")
    public Result<List<ComboRankVO>> combosOfDish(
            @PathVariable Long dishId,
            @RequestParam(defaultValue = "3") int limit) {
        return Result.ok(comboRankService.ofDish(dishId, limit));
    }

    /** 干饭日历：仅本人，month 格式 yyyy-MM，缺省当前月。 */
    @GetMapping("/meal-calendar")
    public Result<MealCalendarVO> mealCalendar(
            @RequestParam(required = false) String month,
            HttpSession session) {
        return Result.ok(mealCalendarService.calendar(current(session).getId(), month));
    }

    /** 三张卡决策器：只读推荐，不写库；候选不足时返回少于 3 张，由前端回落原流程。 */
    @PostMapping("/three-cards")
    public Result<List<ThreeCardVO>> threeCards(PickDTO dto, HttpSession session) {
        return Result.ok(threeCardService.cards(dto, current(session)));
    }

    /** 干饭 Wrapped：仅本人，默认最近 30 天。 */
    @GetMapping("/wrapped")
    public Result<WrappedVO> wrapped(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to,
            HttpSession session) {
        return Result.ok(wrappedService.wrapped(current(session).getId(), from, to));
    }

    /** 口味邻居：只统计公开画像，返回当前用户最像的 Top N。 */
    @GetMapping("/taste-neighbors")
    public Result<List<TasteNeighborVO>> tasteNeighbors(
            @RequestParam(defaultValue = "3") int limit,
            HttpSession session) {
        return Result.ok(tasteNeighborService.neighbors(current(session).getId(), limit));
    }

    /**
     * 许愿池榜单：portal 全站、merchant 当前档口、admin 全站聚合。
     * 商家范围强制使用会话中的 stallId，前端不能越权指定。
     */
    @GetMapping("/wish-board")
    public Result<WishBoardVO> wishBoard(
            @RequestParam(defaultValue = "portal") String scope,
            @RequestParam(defaultValue = "30") int days,
            HttpSession session) {
        LoginUserVO user = current(session);
        if ("merchant".equals(scope)) {
            if (!"STALL".equals(user.getRole()) || user.getStallId() == null) {
                return Result.ok(WishBoardVO.empty("merchant"));
            }
            return Result.ok(wishBoardService.board("merchant", user.getStallId(), days));
        }
        if ("admin".equals(scope)) {
            if (!"ADMIN".equals(user.getRole())) {
                return Result.ok(WishBoardVO.empty("admin"));
            }
            return Result.ok(wishBoardService.board("admin", null, days));
        }
        return Result.ok(wishBoardService.board("portal", null, days));
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        return user;
    }
}
