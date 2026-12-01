package com.fugs.eat.common.enums;

/**
 * 角色：数据库存 0/1/2，Session 里存枚举。
 */
public enum RoleEnum {

    STUDENT(0, "学生"),
    ADMIN(1, "管理员"),
    STALL(2, "档口");

    private final int code;
    private final String desc;

    RoleEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public static RoleEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (RoleEnum role : values()) {
            if (role.code == code) {
                return role;
            }
        }
        return null;
    }

    public static RoleEnum fromName(String name) {
        if (name == null) {
            return null;
        }
        for (RoleEnum role : values()) {
            if (role.name().equalsIgnoreCase(name)) {
                return role;
            }
        }
        return null;
    }

    public int getCode() {
        return code;
    }

    public String getDesc() {
        return desc;
    }
}
