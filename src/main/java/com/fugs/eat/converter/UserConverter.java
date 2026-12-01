package com.fugs.eat.converter;

import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.util.DateUtil;
import com.fugs.eat.vo.AdminUserVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.UserCenterVO;

/**
 * 用户实体转 VO，保证密码不出 Service。
 */
public final class UserConverter {

    private UserConverter() {
    }

    public static LoginUserVO toLoginUser(SysUser user) {
        if (user == null) {
            return null;
        }
        LoginUserVO vo = new LoginUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        vo.setRoleDesc(roleDesc(user.getRole()));
        vo.setStallId(user.getStallId());
        vo.setAvatar(user.getAvatar());
        vo.setStatus(user.getStatus());
        return vo;
    }

    public static UserCenterVO toCenter(SysUser user) {
        if (user == null) {
            return null;
        }
        UserCenterVO vo = new UserCenterVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        vo.setRoleDesc(roleDesc(user.getRole()));
        vo.setCredit(user.getCredit());
        vo.setCreateTime(DateUtil.format(user.getCreateTime()));
        return vo;
    }

    public static AdminUserVO toAdmin(SysUser user) {
        if (user == null) {
            return null;
        }
        AdminUserVO vo = new AdminUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setRole(user.getRole());
        vo.setRoleDesc(roleDesc(user.getRole()));
        vo.setStatus(user.getStatus());
        vo.setStatusDesc(user.getStatus() != null && user.getStatus() == 1 ? "启用" : "禁用");
        vo.setCredit(user.getCredit());
        vo.setCreateTime(DateUtil.format(user.getCreateTime()));
        vo.setLastLoginTime(DateUtil.format(user.getLastLoginTime()));
        return vo;
    }

    private static String roleDesc(String role) {
        RoleEnum roleEnum = RoleEnum.fromName(role);
        return roleEnum == null ? role : roleEnum.getDesc();
    }
}
