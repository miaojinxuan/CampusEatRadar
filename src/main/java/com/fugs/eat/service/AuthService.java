package com.fugs.eat.service;

import com.fugs.eat.dto.LoginDTO;
import com.fugs.eat.dto.RegisterDTO;
import com.fugs.eat.vo.LoginUserVO;

public interface AuthService {

    LoginUserVO login(LoginDTO dto, String ip);

    /**
     * 注册账号。adminInviteCode 非空且校验通过时角色为 ADMIN，否则为 STUDENT。
     *
     * @param clientIp 客户端 IP，用于邀请码失败限流与审计
     */
    void register(RegisterDTO dto, String clientIp);

    void reauth(Long userId, String password);
}
