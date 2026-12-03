package com.fugs.eat.service;

import com.fugs.eat.vo.LoginUserVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * 七天免登录：HMAC 签名 Cookie，不建表、不落库。
 */
public interface RememberMeService {

    /** 登录成功且勾选「7 天免登录」时签发 Cookie。 */
    void issue(HttpServletRequest request, HttpServletResponse response, LoginUserVO user);

    /** 从 Cookie 恢复登录用户；无效、过期、改密、禁用都返回 null 并清除 Cookie。 */
    LoginUserVO resolve(HttpServletRequest request, HttpServletResponse response);

    /** 退出登录时清除 Cookie。 */
    void clear(HttpServletRequest request, HttpServletResponse response);
}
