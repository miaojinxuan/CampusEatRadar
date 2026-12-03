package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.constant.SpotConstants;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.SpotSubmitDTO;
import com.fugs.eat.service.FoodSpotService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.SpotVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 校外宝藏（学生 / 游客），返回 JSP 视图。
 *
 * <p>公开页：/spots 列表、/spots/{id} 详情，已在 spring-mvc.xml 中免登录；
 * 详情不存在或未发布时转 404 视图，避免暴露审核状态。</p>
 *
 * <p>登录页：/spot/submit 投稿、/user/spots 我的投稿；未登录由
 * LoginInterceptor 302 到 /login?redirect=...（方法内另有兜底判断）。</p>
 */
@Controller
public class SpotController {

    @Autowired
    private FoodSpotService foodSpotService;

    @GetMapping("/spots")
    public String list(@RequestParam(required = false) Integer category,
                       @RequestParam(required = false) Integer areaType,
                       @RequestParam(required = false) String keyword,
                       @RequestParam(defaultValue = "1") int pageNum,
                       Model model) {
        PageResult<SpotVO> page = foodSpotService.listPublished(
                category, areaType, keyword, pageNum, 12);
        model.addAttribute("page", page);
        model.addAttribute("category", category);
        model.addAttribute("areaType", areaType);
        model.addAttribute("keyword", keyword);
        model.addAttribute("categoryLabels", SpotConstants.CATEGORY_LABELS);
        model.addAttribute("areaLabels", SpotConstants.AREA_LABELS);
        return "portal/spot/list";
    }

    /** 公开详情；业务层判定可见性，不可见统一按 404 处理。 */
    @GetMapping("/spots/{id}")
    public String detail(@PathVariable Long id, HttpSession session,
                         Model model, HttpServletResponse response) {
        try {
            LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
            SpotVO spot = foodSpotService.detail(id, user == null ? null : user.getId());
            model.addAttribute("spot", spot);
            return "portal/spot/detail";
        } catch (BusinessException e) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return "error/404";
        }
    }

    @GetMapping("/spot/submit")
    public String submitForm(Model model) {
        model.addAttribute("form", new SpotSubmitDTO());
        model.addAttribute("categoryLabels", SpotConstants.CATEGORY_LABELS);
        model.addAttribute("areaLabels", SpotConstants.AREA_LABELS);
        return "portal/spot/submit";
    }

    /** 投稿后进入待审状态；成功后跳我的投稿，业务校验失败回填原表单。 */
    @PostMapping("/spot/submit")
    public String submit(@ModelAttribute("form") SpotSubmitDTO form,
                         HttpSession session, Model model,
                         org.springframework.web.servlet.mvc.support.RedirectAttributes redirect) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            return "redirect:/login";
        }
        try {
            foodSpotService.submit(form, user);
            redirect.addFlashAttribute("message", "投稿已提交，审核通过后会出现在宝藏列表。");
            return "redirect:/user/spots";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("form", form);
            model.addAttribute("categoryLabels", SpotConstants.CATEGORY_LABELS);
            model.addAttribute("areaLabels", SpotConstants.AREA_LABELS);
            return "portal/spot/submit";
        }
    }

    /** 仅返回当前登录用户提交的宝藏，未登录重定向登录页。 */
    @GetMapping("/user/spots")
    public String mine(HttpSession session, Model model) {
        LoginUserVO user = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (user == null) {
            return "redirect:/login";
        }
        model.addAttribute("spots", foodSpotService.mine(user.getId()));
        return "portal/spot/mine";
    }
}
