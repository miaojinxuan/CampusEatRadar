package com.fugs.eat.service;

import com.fugs.eat.vo.InviteCodeVO;
import com.fugs.eat.vo.LoginUserVO;

/**
 * 管理员邀请码：生成与校验。
 * <p>
 * 采用无状态签名码，不建表、不持久化码本身；签名密钥来自配置或本机文件。
 */
public interface InviteCodeService {

    /** 功能是否可用：模式为 signed 且密钥已就绪。 */
    boolean enabled();

    /**
     * 为当前管理员生成邀请码。密钥未就绪、模式不支持时抛业务异常。
     *
     * @param issuer   签发管理员
     * @param ttlHours 有效期小时数，非法值回落到默认值
     */
    InviteCodeVO generate(LoginUserVO issuer, int ttlHours);

    /**
     * 校验邀请码。
     * <p>
     * 为空返回 null（按普通学生注册）；无效、过期、签发人失效、触发限流均抛业务异常。
     *
     * @param code     用户输入的邀请码
     * @param clientIp 客户端 IP，用于失败限流
     */
    InviteCodeVO verify(String code, String clientIp);
}
