package com.fugs.eat.controller.portal;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.NoticeService;
import com.fugs.eat.vo.DishCardVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 公开首页（无需登录）。
 * <p>
 * 除公告外，额外查一条真实「今日食签」和平台统计，保证首页卡片都有真实数据与明确去向。
 */
@Controller
public class IndexController {

    @Autowired
    private NoticeService noticeService;

    @Autowired
    private DishService dishService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("notices", noticeService.published(3));

        DishQueryDTO query = new DishQueryDTO();
        query.setVisibleOnly(true);
        query.setPageSize(1);
        PageResult<DishCardVO> today = dishService.list(query);

        model.addAttribute("todayDish",
                today.getList().isEmpty() ? null : today.getList().get(0));
        model.addAttribute("canteenCount", dishService.listCanteens().size());
        model.addAttribute("stallCount", dishService.listStalls(null).size());
        model.addAttribute("dishCount", today.getTotal());
        return "portal/index";
    }
}
