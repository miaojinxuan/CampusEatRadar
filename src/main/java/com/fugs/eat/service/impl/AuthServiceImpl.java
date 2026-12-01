package com.fugs.eat.service.impl;

import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.converter.UserConverter;
import com.fugs.eat.dto.LoginDTO;
import com.fugs.eat.dto.RegisterDTO;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.mapper.SysUserMapper;
import com.fugs.eat.service.AuthService;
import com.fugs.eat.service.InviteCodeService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.vo.InviteCodeVO;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

/**
 * 认证服务：登录、注册、敏感操作二次校验。
 * <p>
 * 安全要点：
 * - 密码使用 BCrypt 存储与校验，不存明文；
 * - 登录失败累计到阈值后按配置锁定账号，成功登录清零；
 * - 按 IP 做固定窗口限流，防暴力破解；
 * - 账号不存在时也执行一次 BCrypt，避免响应时间差泄露账号是否存在；
 * - 事务对 BusinessException 不回滚，确保失败次数能落库。
 * 依赖表：sys_user。
 */
@Service
public class AuthServiceImpl implements AuthService {

    private static final BCryptPasswordEncoder ENCODER = new BCryptPasswordEncoder();
    /** 用于“账号不存在”分支的假哈希，统一耗时以抵御时序侧信道。 */
    private static final String DUMMY_HASH = ENCODER.encode("dummy-password");
    private static final Pattern USERNAME_PATTERN = Pattern.compile("^[a-zA-Z0-9_]{4,20}$");

    /** 单机 IP 限流计数（多实例需换 Redis）。 */
    private final LocalCache<String, Object> localCache = new LocalCache<>();

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private InviteCodeService inviteCodeService;

    @Autowired
    private OperationLogService operationLogService;

    /** 连续失败多少次后锁定。 */
    @Value("${auth.login.fail-limit:5}")
    private int failLimit;

    /** 锁定时长（分钟）。 */
    @Value("${auth.login.lock-minutes:10}")
    private int lockMinutes;

    /**
     * 登录校验并返回登录态用户。
     * <p>
     * 流程：参数非空 → IP 10 分钟窗口限流（>20 次拒绝）→ 查用户 → 禁用/锁定校验
     * → BCrypt 校验；失败累加计数并在达到阈值时写锁定截止时间，成功则清零并记录登录 IP。
     * 副作用：更新 sys_user 的失败次数/锁定时间/最近登录信息。
     * <p>
     * noRollbackFor：密码错误时要先把失败次数落库，再抛异常；否则事务回滚把计数也滚掉了。
     */
    @Override
    @Transactional(noRollbackFor = BusinessException.class)
    public LoginUserVO login(LoginDTO dto, String ip) {
        String username = trim(dto.getUsername());
        String rawPassword = dto.getPassword();
        if (isEmpty(username) || isEmpty(rawPassword)) {
            throw new BusinessException("请输入账号和密码");
        }

        // IP 维度 10 分钟固定窗口限流，防止撞库
        int ipCount = localCache.increment("login:ip:" + ip, 10 * 60 * 1000L);
        if (ipCount > 20) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS);
        }

        SysUser user = userMapper.selectByUsername(username);
        if (user == null) {
            // 账号不存在也跑一次 BCrypt，避免时间差暴露账号是否存在
            ENCODER.matches(rawPassword, DUMMY_HASH);
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }

        if (user.getStatus() == null || user.getStatus() != 1) {
            if (user.getStatus() != null && user.getStatus() == 2) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(),
                        "账号待审核，请等待管理员审核通过");
            }
            if (user.getStatus() != null && user.getStatus() == 3) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(),
                        "入驻申请未通过，请联系管理员");
            }
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "账号已被禁用");
        }

        LocalDateTime now = LocalDateTime.now();
        // 锁定期内直接拒绝，剩余时间向上取整到分钟
        if (user.getLockUntil() != null && user.getLockUntil().isAfter(now)) {
            long seconds = Duration.between(now, user.getLockUntil()).getSeconds();
            long minutes = Math.max(1, (seconds + 59) / 60);
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(),
                    "账号已锁定，请 " + minutes + " 分钟后重试");
        }

        if (!ENCODER.matches(rawPassword, user.getPassword())) {
            // 密码错误累加失败次数，达到阈值后写入锁定截止时间
            int failCnt = (user.getLoginFailCnt() == null ? 0 : user.getLoginFailCnt()) + 1;
            LocalDateTime lockUntil = failCnt >= failLimit ? now.plusMinutes(lockMinutes) : null;
            userMapper.updateLoginFail(user.getId(), failCnt, lockUntil);
            throw new BusinessException(ResultCode.UNAUTHORIZED.getCode(), "账号或密码错误");
        }

        userMapper.updateLoginSuccess(user.getId(), ip);
        return UserConverter.toLoginUser(user);
    }

    /**
     * 注册账号。校验用户名格式、密码长度与两次一致、昵称长度、用户名唯一；
     * 密码 BCrypt 加密后落库，初始信誉 100、状态 1 启用。
     * <p>
     * 邀请码非空时先校验：通过则角色为 ADMIN，不通过直接报错；为空则注册为学生。
     * 管理员注册成功后写一条审计日志，只记录批次与签发人，不记录码原文。
     * 并发注册同名时由数据库唯一索引兜底。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void register(RegisterDTO dto, String clientIp) {
        String username = trim(dto.getUsername());
        String nickname = trim(dto.getNickname());
        String password = dto.getPassword();
        String confirmPassword = dto.getConfirmPassword();

        if (username == null || !USERNAME_PATTERN.matcher(username).matches()) {
            throw new BusinessException("账号需为 4-20 位字母、数字或下划线");
        }
        if (isEmpty(password) || password.length() < 6 || password.length() > 32) {
            throw new BusinessException("密码长度需为 6-32 位");
        }
        if (!password.equals(confirmPassword)) {
            throw new BusinessException("两次输入的密码不一致");
        }
        if (isEmpty(nickname)) {
            nickname = username;
        }
        if (nickname.length() < 2 || nickname.length() > 20) {
            throw new BusinessException("昵称长度需为 2-20 个字符");
        }
        if (userMapper.selectByUsername(username) != null) {
            throw new BusinessException("用户名已存在");
        }

        // 邀请码为空 = 普通学生；管理员码 = 管理员；食堂商家码 = 商家，默认待审核。
        // 商家只绑定食堂，具体店铺（档口）审核通过后由商家自助上传，故此处 stallId 留空。
        InviteCodeVO invite = inviteCodeService.verify(trim(dto.getAdminInviteCode()), clientIp);
        String role = RoleEnum.STUDENT.name();
        Integer canteenId = null;
        int status = 1;
        if (invite != null) {
            if (RoleEnum.STALL.name().equals(invite.getRole())) {
                role = RoleEnum.STALL.name();
                canteenId = invite.getCanteenId();
                status = 2;
            } else {
                role = RoleEnum.ADMIN.name();
            }
        }

        SysUser user = new SysUser();
        user.setUsername(username);
        user.setNickname(nickname);
        // 只存 BCrypt 哈希；商家账号默认待审核，学生与管理员直接启用
        user.setPassword(ENCODER.encode(password));
        user.setRole(role);
        user.setCanteenId(canteenId);
        user.setStallId(null);
        user.setCredit(100);
        user.setStatus(status);
        userMapper.insert(user);

        if (invite != null) {
            if (RoleEnum.STALL.name().equals(invite.getRole())) {
                operationLogService.record("注册", "REGISTER_STALL", user.getId(),
                        "商家入驻待审核 食堂=" + invite.getCanteenName() + "(" + invite.getCanteenId() + ")"
                                + " 批次=" + invite.getBatch() + " 签发人=" + invite.getIssuerId()
                                + " 店铺待商家自助上传",
                        null, clientIp);
            } else {
                operationLogService.record("注册", "REGISTER_ADMIN", user.getId(),
                        "邀请码注册 批次=" + invite.getBatch() + " 签发人=" + invite.getIssuerId(),
                        null, clientIp);
            }
        }
    }

    /** 敏感操作前的二次密码校验，不产生会话副作用。 */
    @Override
    public void reauth(Long userId, String password) {
        if (isEmpty(password)) {
            throw new BusinessException("请输入密码");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (!ENCODER.matches(password, user.getPassword())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "密码不正确");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }

    private boolean isEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }
}
