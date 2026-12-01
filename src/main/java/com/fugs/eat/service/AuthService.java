package com.fugs.eat.service;

import com.fugs.eat.dto.LoginDTO;
import com.fugs.eat.dto.RegisterDTO;
import com.fugs.eat.vo.LoginUserVO;

public interface AuthService {

    LoginUserVO login(LoginDTO dto, String ip);

    void register(RegisterDTO dto);

    void reauth(Long userId, String password);
}
