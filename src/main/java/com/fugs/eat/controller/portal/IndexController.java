package com.fugs.eat.controller.portal;

import com.fugs.eat.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * 公开首页（无需登录），只做视图渲染，公告取已发布的前 3 条。
 */
@Controller
public class IndexController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("notices", noticeService.published(3));
        return "portal/index";
    }
}
