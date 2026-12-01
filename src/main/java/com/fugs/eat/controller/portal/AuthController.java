package com.fugs.eat.controller.portal;

import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.LoginDTO;
import com.fugs.eat.dto.RegisterDTO;
import com.fugs.eat.dto.ReauthDTO;
import com.fugs.eat.service.AuthService;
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

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpSession;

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

    @Value("${auth.captcha.enabled:false}")
    private boolean captchaEnabled;

    @GetMapping("/login")
    public String loginPage(@RequestParam(required = false) String redirect,
                            HttpSession session, Model model) {
        LoginUserVO current = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        if (current != null) {
            return "redirect:/";
        }
        model.addAttribute("captchaEnabled", captchaEnabled);
        model.addAttribute("redirect", redirect == null ? "" : redirect);
        return "auth/login";
    }

    /** 验证码可选（auth.captcha.enabled）；成功后清理 Model 再跳转，防止参数被拼进 URL。 */
    @PostMapping("/login")
    public String login(LoginDTO dto, HttpServletRequest request, HttpSession session, Model model) {
        model.addAttribute("captchaEnabled", captchaEnabled);
        model.addAttribute("username", dto.getUsername());
        model.addAttribute("redirect", dto.getRedirect());

        try {
            if (captchaEnabled && !checkCaptcha(dto.getCaptcha(), session)) {
                model.addAttribute("error", "验证码不正确");
                return "auth/login";
            }

            LoginUserVO loginUser = authService.login(dto, IpUtil.getClientIp(request));
            request.changeSessionId();
            session.setAttribute(SessionKey.LOGIN_USER, loginUser);
            session.removeAttribute(SessionKey.CAPTCHA_CODE);

            // redirect 视图会把 Model 里的 username 等拼到 URL 上，成功跳转前清空
            model.asMap().clear();
            if (isSafeRedirect(dto.getRedirect())) {
                return "redirect:" + dto.getRedirect();
            }
            return "redirect:/";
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
    public String logout(HttpSession session) {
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

    private boolean checkCaptcha(String input, HttpSession session) {
        Object expected = session.getAttribute(SessionKey.CAPTCHA_CODE);
        session.removeAttribute(SessionKey.CAPTCHA_CODE);
        return expected != null && input != null
                && expected.toString().equalsIgnoreCase(input.trim());
    }

    private boolean isSafeRedirect(String redirect) {
        return redirect != null
                && redirect.startsWith("/")
                && !redirect.startsWith("//")
                && !redirect.startsWith("/api/");
    }
}
