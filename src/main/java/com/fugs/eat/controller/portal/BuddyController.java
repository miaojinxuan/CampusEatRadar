package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.dto.BuddyPostSaveDTO;
import com.fugs.eat.service.BuddyService;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.vo.BuddyPostVO;
import com.fugs.eat.vo.DishDetailVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.TagVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.util.ArrayList;
import java.util.List;

/**
 * 饭搭子前台页面。
 * <p>
 * /buddy 与 /buddy/{id} 公开（未登录也能看列表与详情）；/buddy/new、/buddy/mine、
 * /buddy/save 在方法内兜底校验登录，因为拦截器对 /buddy/* 放行以支持公开详情。
 */
@Controller
public class BuddyController {

    @Autowired
    private BuddyService buddyService;

    @Autowired
    private TagService tagService;

    @Autowired
    private DishService dishService;

    @GetMapping("/buddy")
    public String list(@RequestParam(required = false) Long tagId,
                       @RequestParam(required = false) Integer activityType,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int pageNum,
                       HttpSession session,
                       Model model) {
        LoginUserVO viewer = current(session);
        model.addAttribute("page", buddyService.list(tagId, activityType, keyword, pageNum, 9, viewer));
        model.addAttribute("hotTags", tagService.hot(10));
        model.addAttribute("allTags", tagService.listEnabled(null));
        model.addAttribute("tagId", tagId);
        model.addAttribute("activityType", activityType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("activityLabels", BuddyConstants.ACTIVITY_LABELS);
        return "portal/buddy/list";
    }

    @GetMapping("/buddy/new")
    public String newForm(@RequestParam(required = false) Long dishId,
                          HttpSession session, Model model) {
        if (current(session) == null) {
            return "redirect:/login";
        }
        BuddyPostSaveDTO form = new BuddyPostSaveDTO();
        form.setActivityType(1);
        form.setMaxMembers(4);
        form.setDishId(dishId);
        model.addAttribute("form", form);
        fillDish(model, form);
        model.addAttribute("tagGroups", tagGroups());
        model.addAttribute("activityLabels", BuddyConstants.ACTIVITY_LABELS);
        return "portal/buddy/new";
    }

    /** 发布后进入待审；校验失败回填原表单，不丢用户输入。 */
    @PostMapping("/buddy/save")
    public String save(@ModelAttribute("form") BuddyPostSaveDTO form,
                       HttpSession session,
                       Model model,
                       RedirectAttributes redirect) {
        LoginUserVO user = current(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            buddyService.create(form, user);
            redirect.addFlashAttribute("message", "发布成功，审核通过后会出现在饭搭子列表。");
            return "redirect:/buddy/mine";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("form", form);
            fillDish(model, form);
            model.addAttribute("tagGroups", tagGroups());
            model.addAttribute("activityLabels", BuddyConstants.ACTIVITY_LABELS);
            return "portal/buddy/new";
        }
    }

    @GetMapping("/buddy/mine")
    public String mine(HttpSession session, Model model) {
        LoginUserVO user = current(session);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("mine", buddyService.mine(user.getId()));
        model.addAttribute("applied", buddyService.applied(user.getId()));
        return "portal/buddy/mine";
    }

    /** 公开详情；不可见或不存在统一 404，避免暴露审核状态。 */
    @GetMapping("/buddy/{id}")
    public String detail(@PathVariable Long id, HttpSession session,
                         Model model, HttpServletResponse response) {
        LoginUserVO user = current(session);
        try {
            BuddyPostVO post = buddyService.detail(id, user);
            model.addAttribute("post", post);
            if (user != null) {
                model.addAttribute("applies", buddyService.applies(id, user));
                if (post.isCanMessage()) {
                    model.addAttribute("messages", buddyService.messages(id, user));
                }
            }
            return "portal/buddy/detail";
        } catch (BusinessException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "error/404";
        }
    }

    @PostMapping("/buddy/{id}/close")
    public String close(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
        LoginUserVO user = current(session);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            buddyService.close(id, user);
            redirect.addFlashAttribute("message", "已关闭招募");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/buddy/" + id;
    }

    private LoginUserVO current(HttpSession session) {
        return session == null ? null : (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }

    /**
     * 从菜品详情发起时，把菜品信息与已有标签带进表单，减少用户输入。
     * 菜品不存在或已下架就静默跳过，仍可正常发布不关联菜品的饭搭子。
     */
    private void fillDish(Model model, BuddyPostSaveDTO form) {
        if (form == null || form.getDishId() == null) {
            return;
        }
        try {
            DishDetailVO dish = dishService.detail(form.getDishId());
            model.addAttribute("dish", dish);
            form.setLocation(dish.getCanteenName() + " · " + dish.getStallName());
            form.setTitle("一起吃" + dish.getName());
            List<TagVO> dishTags = tagService.tagsOf(BuddyConstants.TARGET_TYPE_DISH, dish.getId());
            model.addAttribute("dishTags", dishTags);
            if (form.getTagIds() == null || form.getTagIds().isEmpty()) {
                List<Long> ids = new ArrayList<>();
                for (TagVO tag : dishTags) {
                    ids.add(tag.getId());
                }
                form.setTagIds(ids);
            }
        } catch (BusinessException ignored) {
            form.setDishId(null);
        }
    }

    /** 按 scope 分组，便于发布页按“兴趣/口味/场景/通用”分块展示。 */
    private java.util.Map<Integer, java.util.List<com.fugs.eat.vo.TagVO>> tagGroups() {
        java.util.Map<Integer, java.util.List<com.fugs.eat.vo.TagVO>> groups = new java.util.LinkedHashMap<>();
        for (com.fugs.eat.vo.TagVO tag : tagService.listEnabled(null)) {
            groups.computeIfAbsent(tag.getScope(), k -> new java.util.ArrayList<>()).add(tag);
        }
        return groups;
    }
}
