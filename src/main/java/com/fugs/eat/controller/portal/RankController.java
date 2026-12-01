package com.fugs.eat.controller.portal;

import com.fugs.eat.service.RankService;
import com.fugs.eat.vo.RankItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.math.BigDecimal;
import java.util.List;

/**
 * 公开榜单页（无需登录）：口碑 / 热度 / 性价比与规则说明。
 * type 非法时静默回落到口碑榜。
 */
@Controller
public class RankController {

    @Autowired
    private RankService rankService;

    @Value("${rank.min-reviews:3}")
    private int minReviews;

    @Value("${score.half-life-days:30}")
    private double halfLifeDays;

    @Value("${rank.prior-weight:10}")
    private int priorWeight;

    @Value("${rank.prior-score:3.50}")
    private BigDecimal priorScore;

    @GetMapping("/ranks")
    public String ranks(@RequestParam(required = false) String type, Model model) {
        String safeType = normalize(type);
        List<RankItemVO> items = rankService.rank(safeType, 30);
        model.addAttribute("type", safeType);
        model.addAttribute("items", items);
        model.addAttribute("minReviews", minReviews);
        return "portal/rank/index";
    }

    @GetMapping("/rank/rule")
    public String rule(Model model) {
        model.addAttribute("minReviews", minReviews);
        model.addAttribute("halfLifeDays", halfLifeDays);
        model.addAttribute("priorWeight", priorWeight);
        model.addAttribute("priorScore", priorScore);
        return "portal/rank/rule";
    }

    private String normalize(String type) {
        if ("hot".equals(type) || "value".equals(type)) {
            return type;
        }
        return "rating";
    }
}
