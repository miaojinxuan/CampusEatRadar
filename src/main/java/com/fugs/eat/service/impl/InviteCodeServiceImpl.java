package com.fugs.eat.service.impl;

import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.invite.InviteCodeCodec;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.mapper.CanteenMapper;
import com.fugs.eat.mapper.SysUserMapper;
import com.fugs.eat.service.InviteCodeService;
import com.fugs.eat.vo.InviteCodeVO;
import com.fugs.eat.vo.LoginUserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.SecureRandom;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * 管理员邀请码实现：HMAC 无状态签名码。
 * <p>
 * 密钥优先级：{@code admin.invite.secret} 配置 → 本机密钥文件。
 * 本机文件不存在时首次使用自动生成 32 字节随机密钥并落盘，避免把密钥提交进仓库。
 * 未配置且文件不可写时功能关闭（fail-closed），绝不允许空密钥通过。
 * 失败限流复用 {@link LocalCache} 固定窗口计数，key 按客户端 IP。
 */
@Service
public class InviteCodeServiceImpl implements InviteCodeService {

    private static final Logger log = LoggerFactory.getLogger(InviteCodeServiceImpl.class);

    private static final String MODE_SIGNED = "signed";
    private static final int DEFAULT_TTL_HOURS = 24;
    private static final int[] ALLOWED_TTL_HOURS = {2, 12, 24, 72};
    private static final long SECONDS_PER_HOUR = 3600L;
    private static final int DEFAULT_SECRET_BYTES = 32;
    private static final String DEFAULT_SECRET_FILE = ".local/share/campus-eat/admin-invite.secret";
    private static final DateTimeFormatter EXPIRE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final char[] HEX = "0123456789abcdef".toCharArray();
    private static final SecureRandom RANDOM = new SecureRandom();

    /** 单机失败计数（多实例需换 Redis）。 */
    private final LocalCache<String, Object> localCache = new LocalCache<>();

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private CanteenMapper canteenMapper;

    @Value("${admin.invite.mode:signed}")
    private String mode;

    @Value("${admin.invite.secret:}")
    private String configuredSecret;

    /** 密钥文件路径：为空时回落到 ${user.home}/.local/share/campus-eat/admin-invite.secret。 */
    @Value("${admin.invite.secret-file:}")
    private String configuredSecretFile;

    @Value("${admin.invite.ttl-hours:24}")
    private int defaultTtlHours;

    @Value("${admin.invite.fail-limit:5}")
    private int failLimit;

    @Value("${admin.invite.fail-window-minutes:10}")
    private int failWindowMinutes;

    /** 首次使用时初始化；置 null 表示当前不可用。 */
    private volatile byte[] secret;

    private volatile boolean secretInitialized;

    @Override
    public boolean enabled() {
        return isSignedMode() && secret() != null;
    }

    @Override
    public InviteCodeVO generate(LoginUserVO issuer, int ttlHours) {
        if (!isSignedMode()) {
            throw new BusinessException("邀请码功能未开启");
        }
        if (issuer == null || issuer.getId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        byte[] key = secret();
        if (key == null) {
            throw new BusinessException("邀请码功能未开启");
        }

        int ttl = normalizeTtl(ttlHours);
        long expireAtSeconds = nowSeconds() + ttl * SECONDS_PER_HOUR;
        String nonce = InviteCodeCodec.randomNonce();
        String code = InviteCodeCodec.encode(expireAtSeconds, issuer.getId(), nonce, key);

        InviteCodeVO vo = new InviteCodeVO();
        vo.setCode(code);
        vo.setIssuerId(issuer.getId());
        vo.setBatch(nonce.toUpperCase(Locale.ROOT));
        vo.setTtlHours(ttl);
        vo.setExpireAtSeconds(expireAtSeconds);
        vo.setExpireAtText(LocalDateTime
                .ofInstant(Instant.ofEpochSecond(expireAtSeconds), ZoneId.systemDefault())
                .format(EXPIRE_FORMAT));
        vo.setRole(RoleEnum.ADMIN.name());
        return vo;
    }

    @Override
    public InviteCodeVO generateCanteen(LoginUserVO issuer, Integer canteenId, int ttlHours) {
        if (!isSignedMode()) {
            throw new BusinessException("邀请码功能未开启");
        }
        if (issuer == null || issuer.getId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        byte[] key = secret();
        if (key == null) {
            throw new BusinessException("邀请码功能未开启");
        }
        if (canteenId == null) {
            throw new BusinessException("请选择食堂");
        }
        Canteen canteen = canteenMapper.selectById(canteenId);
        if (canteen == null) {
            throw new BusinessException("食堂不存在");
        }
        if (canteen.getStatus() == null || canteen.getStatus() != 1) {
            throw new BusinessException("食堂已停用，不能生成邀请码");
        }

        int ttl = normalizeTtl(ttlHours);
        long expireAtSeconds = nowSeconds() + ttl * SECONDS_PER_HOUR;
        String nonce = InviteCodeCodec.randomNonce();
        String code = InviteCodeCodec.encodeCanteen(expireAtSeconds, issuer.getId(),
                canteenId, nonce, key);

        InviteCodeVO vo = new InviteCodeVO();
        vo.setCode(code);
        vo.setIssuerId(issuer.getId());
        vo.setBatch(nonce.toUpperCase(Locale.ROOT));
        vo.setTtlHours(ttl);
        vo.setExpireAtSeconds(expireAtSeconds);
        vo.setExpireAtText(LocalDateTime
                .ofInstant(Instant.ofEpochSecond(expireAtSeconds), ZoneId.systemDefault())
                .format(EXPIRE_FORMAT));
        vo.setRole(RoleEnum.STALL.name());
        vo.setCanteenId(canteen.getId());
        vo.setCanteenName(canteen.getName());
        return vo;
    }

    @Override
    @Deprecated
    public InviteCodeVO generateStall(LoginUserVO issuer, Long stallId, int ttlHours) {
        return generateCanteen(issuer, stallId == null ? null : stallId.intValue(), ttlHours);
    }

    @Override
    public InviteCodeVO verify(String code, String clientIp) {
        if (code == null || code.trim().isEmpty()) {
            // 不填邀请码 = 普通注册，不进入校验，也不计失败次数
            return null;
        }
        if (!isSignedMode()) {
            throw new BusinessException("邀请码功能未开启");
        }
        byte[] key = secret();
        if (key == null) {
            throw new BusinessException("邀请码功能未开启");
        }

        String limitKey = "invite:fail:" + (clientIp == null || clientIp.trim().isEmpty()
                ? "unknown" : clientIp.trim());
        long windowMillis = failWindowMinutes * 60L * 1000L;
        int attempts = localCache.increment(limitKey, windowMillis);
        if (attempts > failLimit) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "尝试过于频繁，请稍后再试");
        }

        InviteCodeCodec.Payload payload = InviteCodeCodec.decode(code, key);
        if (payload == null || payload.getExpireAtSeconds() <= nowSeconds()) {
            // 对外不区分签名错误与过期，避免给攻击者反馈
            throw new BusinessException("邀请码无效或已过期");
        }

        SysUser issuer = userMapper.selectById(payload.getIssuerId());
        if (issuer == null
                || !RoleEnum.ADMIN.name().equals(issuer.getRole())
                || issuer.getStatus() == null
                || issuer.getStatus() != 1) {
            throw new BusinessException("邀请码签发人已失效");
        }

        // 校验通过后清零失败计数，避免历史失败影响后续正常使用
        localCache.resetCounter(limitKey);

        InviteCodeVO vo = new InviteCodeVO();
        vo.setCode(code.trim());
        vo.setIssuerId(payload.getIssuerId());
        vo.setBatch(payload.getBatch());
        vo.setTtlHours(0);
        vo.setExpireAtSeconds(payload.getExpireAtSeconds());
        vo.setExpireAtText(LocalDateTime
                .ofInstant(Instant.ofEpochSecond(payload.getExpireAtSeconds()), ZoneId.systemDefault())
                .format(EXPIRE_FORMAT));
        vo.setRole(payload.getRole());
        if (payload.isCanteen()) {
            Canteen canteen = canteenMapper.selectById(payload.getCanteenId());
            if (canteen == null || canteen.getStatus() == null || canteen.getStatus() != 1) {
                throw new BusinessException("邀请码对应食堂已停用，请联系管理员");
            }
            vo.setCanteenId(canteen.getId());
            vo.setCanteenName(canteen.getName());
        }
        return vo;
    }

    private boolean isSignedMode() {
        return mode != null && MODE_SIGNED.equalsIgnoreCase(mode.trim());
    }

    private int normalizeTtl(int ttlHours) {
        for (int allowed : ALLOWED_TTL_HOURS) {
            if (allowed == ttlHours) {
                return ttlHours;
            }
        }
        for (int allowed : ALLOWED_TTL_HOURS) {
            if (allowed == defaultTtlHours) {
                return defaultTtlHours;
            }
        }
        return DEFAULT_TTL_HOURS;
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

    /** 从本机文件读取密钥；不存在则生成并落盘。读不到也写不了时返回 null（关闭功能）。 */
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
            byte[] raw = new byte[DEFAULT_SECRET_BYTES];
            RANDOM.nextBytes(raw);
            String value = toHex(raw);
            Files.write(path, value.getBytes(StandardCharsets.UTF_8));
            log.info("已生成本机管理员邀请码密钥文件: {}", path);
            return value.getBytes(StandardCharsets.UTF_8);
        } catch (IOException e) {
            log.warn("管理员邀请码密钥不可用，功能已关闭: {}", path, e);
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
