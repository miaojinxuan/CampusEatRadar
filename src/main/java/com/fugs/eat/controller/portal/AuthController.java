package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.LoginDTO;
import com.fugs.eat.dto.RegisterDTO;
import com.fugs.eat.dto.ReauthDTO;
import com.fugs.eat.service.AuthService;
import com.fugs.eat.service.CaptchaService;
import com.fugs.eat.service.RememberMeService;
import com.fugs.eat.util.CookieUtil;
import com.fugs.eat.util.IpUtil;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

/**
 * 登录 / 注册 / 登出 / 二次认证（所有角色），返回 JSP 或少量 JSON。
 *
 * <p>/login、/register 在 spring-mvc.xml 中免登录；登录成功会 changeSessionId
 * 防会话固定，redirect 参数只接受站内相对路径，避免开放重定向。</p>
 *
 * <p>/api/auth/reauth 为高危操作（如导出）续 5 分钟二次认证窗口，
 * 未登录直接抛 UNAUTHORIZED。</p>
 */
@Controller
public class AuthController {

    @Autowired
    private AuthService authService;

    @Autowired
    private CaptchaService captchaService;

    @Autowired
    private RememberMeService rememberMeService;

    @Value("${auth.captcha.enabled:false}")
    private boolean captchaEnabled;

    @Value("${cookie.secure:false}")
    private boolean cookieSecure;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect,
                            HttpSession session, Model model) {
        LoginUserVO current = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (current != null) {
            return "redirect:" + homeFor(current);
        }
        model.addAttribute("captchaEnabled", captchaEnabled);
        model.addAttribute("redirect", redirect == null ? "" : redirect);
        return "auth/login";
    }

    /** 验证码可选（auth.captcha.enabled）；成功后清理 Model 再跳转，防止参数被拼进 URL。 */
    @PostMapping("/login")
    public String login(LoginDTO dto, HttpServletRequest request, HttpServletResponse response,
                        HttpSession session, Model model) {
        model.addAttribute("captchaEnabled", captchaEnabled);
        model.addAttribute("username", dto.getUsername());
        model.addAttribute("redirect", dto.getRedirect());
        model.addAttribute("rememberMe", dto.isRememberMe());

        try {
            if (captchaEnabled && !checkCaptcha(dto.getCaptcha(), request, response)) {
                model.addAttribute("error", "验证码不正确");
                return "auth/login";
            }

            LoginUserVO loginUser = authService.login(dto, IpUtil.getClientIp(request));
            request.changeSessionId();
            session.setAttribute(SessionKey.LOGIN_USER, loginUser);

            if (dto.isRememberMe()) {
                rememberMeService.issue(request, response, loginUser);
            }

            // redirect 视图会把 Model 里的 username 等拼到 URL 上，成功跳转前清空
            model.asMap().clear();
            if (isSafeRedirect(dto.getRedirect())) {
                return "redirect:" + dto.getRedirect();
            }
            return "redirect:" + homeFor(loginUser);
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/login";
        }
    }

    @GetMapping("/register")
    public String registerPage(HttpSession session) {
        LoginUserVO current = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (current != null) {
            return "redirect:/";
        }
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(RegisterDTO dto, HttpServletRequest request, Model model) {
        model.addAttribute("username", dto.getUsername());
        model.addAttribute("nickname", dto.getNickname());
        try {
            // 邀请码只透传给服务层校验，不回显到 Model，避免泄露到页面
            authService.register(dto, IpUtil.getClientIp(request));
            model.asMap().clear();
            return "redirect:/login?registered=1";
        } catch (BusinessException e) {
            model.addAttribute("error", e.getMessage());
            return "auth/register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpServletRequest request, HttpServletResponse response, HttpSession session) {
        rememberMeService.clear(request, response);
        if (session != null) {
            session.invalidate();
        }
        return "redirect:/login?logout=1";
    }

    /**
     * 高危操作前重新输入密码，成功时间戳写入 Session，
     * ReauthInterceptor 据此放行 /admin/export/** 等接口 5 分钟。
     */
    @PostMapping("/api/auth/reauth")
    @ResponseBody
    public Result<Void> reauth(ReauthDTO dto, HttpSession session) {
        LoginUserVO loginUser = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (loginUser == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        authService.reauth(loginUser.getId(), dto.getPassword());
        session.setAttribute(SessionKey.REAUTH_AT, System.currentTimeMillis());
        return Result.ok();
    }

    /**
     * 验证码答案存放在本机内存，captchaId 通过 HttpOnly Cookie 往返；
     * 校验后无论对错都删除缓存并清除 Cookie，下一次渲染登录页会重新取图。
     */
    private boolean checkCaptcha(String input, HttpServletRequest request, HttpServletResponse response) {
        String captchaId = CookieUtil.read(request, CaptchaService.COOKIE_NAME);
        boolean valid = captchaService.verify(captchaId, input);
        CookieUtil.clear(response, CaptchaService.COOKIE_NAME, request.getContextPath(), cookieSecure);
        return valid;
    }

    private boolean isSafeRedirect(String redirect) {
        return redirect != null
                && redirect.startsWith("/")
                && !redirect.startsWith("//")
                && !redirect.startsWith("/api/");
    }

    /** 按角色进入对应首页：管理员后台、商家工作台、学生前台。 */
    private String homeFor(LoginUserVO user) {
        if (user == null) {
            return "/";
        }
        if (RoleEnum.STALL.name().equals(user.getRole())) {
            return "/merchant/dashboard";
        }
        if (RoleEnum.ADMIN.name().equals(user.getRole())) {
            return "/admin/dashboard";
        }
        return "/";
    }
}
