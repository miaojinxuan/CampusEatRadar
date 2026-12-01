package com.fugs.eat.dto;

/**
 * 注册表单。
 */
public class RegisterDTO {

    private String username;
    private String nickname;
    private String password;
    private String confirmPassword;
    /** 选填：填写有效管理员邀请码则注册为管理员。 */
    private String adminInviteCode;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getConfirmPassword() {
        return confirmPassword;
    }

    public void setConfirmPassword(String confirmPassword) {
        this.confirmPassword = confirmPassword;
    }

    public String getAdminInviteCode() {
        return adminInviteCode;
    }

    public void setAdminInviteCode(String adminInviteCode) {
        this.adminInviteCode = adminInviteCode;
    }
}
