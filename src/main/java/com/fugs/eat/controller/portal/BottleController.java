package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.dto.BottleReplyDTO;
import com.fugs.eat.dto.BottleReportDTO;
import com.fugs.eat.dto.BottleSaveDTO;
import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.service.BottleService;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.vo.BottleVO;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

/**
 * 漂流瓶前台页面（需登录）。
 * 匿名只隐藏身份，所有内容仍绑定 user_id，便于审核追责。
 */
@Controller
public class BottleController {

    @Autowired
    private BottleService bottleService;

    @Autowired
    private TagService tagService;

    @Autowired
    private DishService dishService;

    @GetMapping("/bottle")
    public String index(HttpSession session, Model model) {
        LoginUserVO user = current(session);
        model.addAttribute("bottles", bottleService.today(user.getId()));
        return "portal/bottle/index";
    }

    @GetMapping("/bottle/new")
    public String newPage(Model model) {
        model.addAttribute("tags", tagService.listEnabled(null));
        DishQueryDTO query = new DishQueryDTO();
        query.setPageSize(200);
        query.setVisibleOnly(true);
        model.addAttribute("dishes", dishService.list(query).getList());
        return "portal/bottle/new";
    }

    @PostMapping("/bottle")
    public String create(@ModelAttribute BottleSaveDTO dto,
                         HttpSession session,
                         RedirectAttributes redirect) {
        LoginUserVO user = current(session);
        try {
            bottleService.create(user.getId(), dto);
            redirect.addFlashAttribute("message", "投瓶已提交，审核结果见“我的漂流瓶”");
            return "redirect:/bottle/mine";
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
            redirect.addFlashAttribute("form", dto);
            return "redirect:/bottle/new";
        }
    }

    @GetMapping("/bottle/mine")
    public String mine(HttpSession session, Model model) {
        LoginUserVO user = current(session);
        model.addAttribute("bottles", bottleService.mine(user.getId()));
        model.addAttribute("replied", bottleService.replied(user.getId()));
        return "portal/bottle/mine";
    }

    @GetMapping("/bottle/{id}")
    public String detail(@PathVariable Long id, HttpSession session, Model model) {
        LoginUserVO user = current(session);
        boolean admin = RoleEnum.ADMIN.name().equals(user.getRole());
        BottleVO bottle = bottleService.detail(id, user.getId(), admin);
        model.addAttribute("bottle", bottle);
        return "portal/bottle/detail";
    }

    @PostMapping("/bottle/{id}/reply")
    public String reply(@PathVariable Long id,
                        @ModelAttribute BottleReplyDTO dto,
                        HttpSession session,
                        RedirectAttributes redirect) {
        LoginUserVO user = current(session);
        try {
            bottleService.reply(id, user.getId(), dto);
            redirect.addFlashAttribute("message", "回应已提交，审核通过后展示");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bottle/" + id;
    }

    @PostMapping("/bottle/{id}/report")
    public String report(@PathVariable Long id,
                         @RequestParam String reason,
                         HttpSession session,
                         RedirectAttributes redirect) {
        LoginUserVO user = current(session);
        try {
            BottleReportDTO dto = new BottleReportDTO();
            dto.setTargetType(1);
            dto.setTargetId(id);
            dto.setReason(reason);
            bottleService.report(user.getId(), dto);
            redirect.addFlashAttribute("message", "举报已提交，管理员会尽快处理");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bottle/" + id;
    }

    @PostMapping("/bottle/{id}/appeal")
    public String appeal(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        LoginUserVO user = current(session);
        try {
            bottleService.appeal(id, user.getId());
            redirect.addFlashAttribute("message", "申诉已提交，管理员会尽快复审");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bottle/mine";
    }

    @PostMapping("/bottle/{id}/close")
    public String close(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        LoginUserVO user = current(session);
        try {
            bottleService.close(id, user.getId());
            redirect.addFlashAttribute("message", "已收瓶，不再接收新回应");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/bottle/" + id;
    }

    private LoginUserVO current(HttpSession session) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            throw new BusinessException("请先登录");
        }
        return user;
    }
}
