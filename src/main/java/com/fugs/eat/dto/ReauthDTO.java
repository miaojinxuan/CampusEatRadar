package com.fugs.eat.dto;

/**
 * 二次认证：高危操作前重新输入密码。
 */
public class ReauthDTO {

    private String password;

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }
}
