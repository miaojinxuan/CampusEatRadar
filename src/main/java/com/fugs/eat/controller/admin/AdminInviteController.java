package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.result.Result;
import com.fugs.eat.mapper.CanteenMapper;
import com.fugs.eat.service.InviteCodeService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.util.IpUtil;
import com.fugs.eat.vo.InviteCodeVO;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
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
 * 后台管理员邀请码：生成页与生成接口，仅 ADMIN 可访问。
 * <p>
 * 生成的码不落库、不写 Session，只在响应里返回一次；页面刷新即消失。
 * 生成动作写审计日志，只记录批次与有效期，不记录码原文。
 */
@Controller
@RequireRole(RoleEnum.ADMIN)
public class AdminInviteController {

    @Autowired
    private InviteCodeService inviteCodeService;

    @Autowired
    private CanteenMapper canteenMapper;

    @Autowired
    private OperationLogService operationLogService;

    @GetMapping("/admin/invite")
    public String page(Model model) {
        model.addAttribute("inviteEnabled", inviteCodeService.enabled());
        model.addAttribute("canteens", canteenMapper.selectEnabled());
        return "admin/invite";
    }

    /**
     * 生成接口放在 /api/ 下，异常统一走 JSON，不会返回 HTML 错误页。
     * 响应禁止缓存，避免邀请码被浏览器或中间层留存。
     */
    @PostMapping("/api/admin/invite/generate")
    @ResponseBody
    public Result<InviteCodeVO> generate(@RequestParam(defaultValue = "24") int ttlHours,
                                         HttpSession session,
                                         HttpServletRequest request,
                                         HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        LoginUserVO current = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        InviteCodeVO invite = inviteCodeService.generate(current, ttlHours);
        operationLogService.record("注册", "INVITE_GENERATE",
                current == null ? null : current.getId(),
                "批次=" + invite.getBatch() + " 有效期=" + invite.getTtlHours() + "h",
                current, IpUtil.getClientIp(request));
        return Result.ok(invite);
    }

    /**
     * 生成食堂商家邀请码：码内只绑定食堂，注册后为 STALL 且默认待审核；
     * 审核通过后商家登录自行上传具体店铺（档口）。
     */
    @PostMapping("/api/admin/invite/canteen/generate")
    @ResponseBody
    public Result<InviteCodeVO> generateCanteen(@RequestParam Integer canteenId,
                                                @RequestParam(defaultValue = "24") int ttlHours,
                                                HttpSession session,
                                                HttpServletRequest request,
                                                HttpServletResponse response) {
        response.setHeader("Cache-Control", "no-store");
        LoginUserVO current = (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
        InviteCodeVO invite = inviteCodeService.generateCanteen(current, canteenId, ttlHours);
        operationLogService.record("注册", "INVITE_CANTEEN_GENERATE",
                current == null ? null : current.getId(),
                "食堂=" + invite.getCanteenName() + "(" + invite.getCanteenId() + ")"
                        + " 批次=" + invite.getBatch() + " 有效期=" + invite.getTtlHours() + "h",
                current, IpUtil.getClientIp(request));
        return Result.ok(invite);
    }
}
