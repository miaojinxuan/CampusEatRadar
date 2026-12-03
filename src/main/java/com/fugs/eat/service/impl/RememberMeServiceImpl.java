package com.fugs.eat.service.impl;

import com.fugs.eat.common.auth.RememberMeCodec;
import com.fugs.eat.converter.UserConverter;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.mapper.SysUserMapper;
import com.fugs.eat.service.RememberMeService;
import com.fugs.eat.util.CookieUtil;
import com.fugs.eat.vo.LoginUserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;

/**
 * 七天免登录实现：HMAC 签名 Cookie。
 * <p>
 * 签名材料包含数据库中的密码哈希，改密即失效；Cookie 里只有 userId、过期时间与签名。
 * 密钥优先级：配置 → 本机文件（不存在则自动生成），避免把密钥提交进仓库。
 * 密钥不可用时功能自动关闭，不影响普通账号密码登录。
 */
@Service
public class RememberMeServiceImpl implements RememberMeService {

    private static final Logger log = LoggerFactory.getLogger(RememberMeServiceImpl.class);

    private static final String DEFAULT_COOKIE_NAME = "CE_REMEMBER";
    private static final int DEFAULT_DAYS = 7;
    private static final int MIN_DAYS = 1;
    private static final int MAX_DAYS = 30;
    private static final long SECONDS_PER_DAY = 86400L;
    private static final int SECRET_BYTES = 32;
    private static final String DEFAULT_SECRET_FILE = ".local/share/campus-eat/remember.secret";
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    @Autowired
    private SysUserMapper userMapper;

    @Value("${auth.remember.enabled:true}")
    private boolean enabled;

    @Value("${auth.remember.days:7}")
    private int days;

    @Value("${auth.remember.cookie-name:CE_REMEMBER}")
    private String cookieName;

    @Value("${auth.remember.secret:}")
    private String configuredSecret;

    @Value("${auth.remember.secret-file:}")
    private String configuredSecretFile;

    @Value("${cookie.secure:false}")
    private boolean cookieSecure;

    private volatile byte[] secret;
    private volatile boolean secretInitialized;

    @Override
    public void issue(HttpServletRequest request, HttpServletResponse response, LoginUserVO user) {
        if (!enabled || user == null || user.getId() == null) {
            return;
        }
        SysUser dbUser = userMapper.selectById(user.getId());
        if (!isActive(dbUser)) {
            return;
        }
        byte[] key = secret();
        if (key == null) {
            return;
        }
        long expireAtSeconds = nowSeconds() + normalizedDays() * SECONDS_PER_DAY;
        String token = RememberMeCodec.encode(user.getId(), expireAtSeconds, dbUser.getPassword(), key);
        CookieUtil.write(response, cookieName(), token, normalizedDays() * (int) SECONDS_PER_DAY,
                cookiePath(request), cookieSecure);
    }

    @Override
    public LoginUserVO resolve(HttpServletRequest request, HttpServletResponse response) {
        if (!enabled) {
            return null;
        }
        String token = CookieUtil.read(request, cookieName());
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        Long userId = RememberMeCodec.userIdOf(token);
        if (userId == null) {
            clear(request, response);
            return null;
        }
        SysUser dbUser = userMapper.selectById(userId);
        if (!isActive(dbUser)) {
            clear(request, response);
            return null;
        }
        byte[] key = secret();
        if (key == null) {
            return null;
        }
        RememberMeCodec.Payload payload = RememberMeCodec.decode(token, dbUser.getPassword(), key);
        if (payload == null || payload.getExpireAtSeconds() <= nowSeconds()) {
            clear(request, response);
            return null;
        }
        return UserConverter.toLoginUser(dbUser);
    }

    @Override
    public void clear(HttpServletRequest request, HttpServletResponse response) {
        CookieUtil.clear(response, cookieName(), cookiePath(request), cookieSecure);
    }

    private boolean isActive(SysUser user) {
        return user != null
                && user.getStatus() != null
                && user.getStatus() == 1
                && user.getPassword() != null
                && !user.getPassword().isEmpty();
    }

    private String cookieName() {
        return cookieName == null || cookieName.trim().isEmpty()
                ? DEFAULT_COOKIE_NAME : cookieName.trim();
    }

    private int normalizedDays() {
        if (days < MIN_DAYS || days > MAX_DAYS) {
            return DEFAULT_DAYS;
        }
        return days;
    }

    private String cookiePath(HttpServletRequest request) {
        String contextPath = request.getContextPath();
        return contextPath == null || contextPath.isEmpty() ? "/" : contextPath;
    }

    private long nowSeconds() {
        return System.currentTimeMillis() / 1000L;
    }

    /** 双重检查初始化密钥；返回 null 表示功能不可用。 */
    private byte[] secret() {
        if (secretInitialized) {
            return secret;
        }
        synchronized (this) {
            if (secretInitialized) {
                return secret;
            }
            String configured = configuredSecret == null ? "" : configuredSecret.trim();
            if (!configured.isEmpty()) {
                secret = configured.getBytes(StandardCharsets.UTF_8);
            } else {
                secret = loadOrCreateFileSecret();
            }
            secretInitialized = true;
            return secret;
        }
    }

    private byte[] loadOrCreateFileSecret() {
        Path path = secretFilePath();
        try {
            if (Files.exists(path)) {
                String value = new String(Files.readAllBytes(path), StandardCharsets.UTF_8).trim();
                if (!value.isEmpty()) {
                    return value.getBytes(StandardCharsets.UTF_8);
                }
            }
            Path parent = path.getParent();
            if (parent != null) {
                Files.createDirectories(parent);
            }
            byte[] raw = new byte[SECRET_BYTES];
            RANDOM.nextBytes(raw);
            String value = toHex(raw);
            Files.write(path, value.getBytes(StandardCharsets.UTF_8));
            log.info("已生成本机免登录签名密钥文件: {}", path);
            return value.getBytes(StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.warn("免登录签名密钥不可用，功能已关闭: {}", path, e);
            return null;
        }
    }

    private Path secretFilePath() {
        String configured = configuredSecretFile == null ? "" : configuredSecretFile.trim();
        if (!configured.isEmpty()) {
            return Paths.get(configured);
        }
        return Paths.get(System.getProperty("user.home"), DEFAULT_SECRET_FILE);
    }

    private String toHex(byte[] bytes) {
        char[] chars = new char[bytes.length * 2];
        for (int i = 0; i < bytes.length; i++) {
            int b = bytes[i] & 0xFF;
            chars[i * 2] = HEX[b >>> 4];
            chars[i * 2 + 1] = HEX[b & 0x0F];
        }
        return new String(chars);
    }
}
