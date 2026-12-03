package com.fugs.eat.controller.portal;

import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 前台公告详情：只展示已发布公告，未发布/不存在统一 404。
 */
@Controller
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/notice/{id}")
    public String detail(@PathVariable Integer id, Model model, HttpServletResponse response) {
        try {
            model.addAttribute("notice", noticeService.publishedDetail(id));
            return "portal/notice/detail";
        } catch (BusinessException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "error/404";
        }
    }
}
