package com.fugs.eat.service.impl;

import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.converter.UserConverter;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.mapper.CanteenMapper;
import com.fugs.eat.mapper.FavoriteMapper;
import com.fugs.eat.mapper.PickLogMapper;
import com.fugs.eat.mapper.ReviewMapper;
import com.fugs.eat.mapper.StallMapper;
import com.fugs.eat.mapper.SysUserMapper;
import com.fugs.eat.service.UserService;
import com.fugs.eat.vo.AdminUserVO;
import com.fugs.eat.vo.UserCenterVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 用户中心与后台用户管理服务。
 * <p>
 * 个人中心只读聚合评价/收藏/抽取计数；后台支持分页查询与启用禁用。
 * 禁用/启用走状态机 status 0/1，禁止管理员禁用当前登录账号。
 * 依赖表：sys_user、review、favorite、pick_log。
 */
@Service
public class UserServiceImpl implements UserService {

    @Autowired
    private SysUserMapper userMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private FavoriteMapper favoriteMapper;

    @Autowired
    private PickLogMapper pickLogMapper;

    @Autowired
    private StallMapper stallMapper;

    @Autowired
    private CanteenMapper canteenMapper;

    /** 个人中心：用户基础信息 + 评价/收藏/抽取数量。 */
    @Override
    public UserCenterVO getCenter(Long userId) {
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        UserCenterVO vo = UserConverter.toCenter(user);
        // 只读聚合，不反向依赖 M3/M5/M6 的 Service
        vo.setReviewCount(reviewMapper.countByUser(userId));
        vo.setFavoriteCount(favoriteMapper.countByUser(userId));
        vo.setPickCount(pickLogMapper.countByUser(userId));
        return vo;
    }

    /** 后台用户分页，keyword/role 为空不参与过滤；pageSize 上限 50。 */
    @Override
    public PageResult<AdminUserVO> listUsers(int pageNum, int pageSize, String keyword,
                                             String role, Integer status) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 50);

        PageHelper.startPage(safePageNum, safePageSize);
        List<SysUser> users = userMapper.selectPage(trim(keyword), trim(role), status);
        PageInfo<SysUser> pageInfo = new PageInfo<>(users);

        List<AdminUserVO> list = new ArrayList<>(users.size());
        Map<Long, String> stallNames = new HashMap<>();
        Map<Integer, String> canteenNames = new HashMap<>();
        for (SysUser user : users) {
            AdminUserVO vo = UserConverter.toAdmin(user);
            if (vo.getCanteenId() != null) {
                Integer canteenId = vo.getCanteenId();
                if (!canteenNames.containsKey(canteenId)) {
                    Canteen canteen = canteenMapper.selectById(canteenId);
                    canteenNames.put(canteenId, canteen == null ? null : canteen.getName());
                }
                vo.setCanteenName(canteenNames.get(canteenId));
            }
            if (vo.getStallId() != null) {
                Long stallId = vo.getStallId();
                if (!stallNames.containsKey(stallId)) {
                    Stall stall = stallMapper.selectById(stallId);
                    stallNames.put(stallId, stall == null ? null : stall.getName());
                }
                vo.setStallName(stallNames.get(stallId));
            }
            list.add(vo);
        }
        return PageResult.of(pageInfo.getTotal(), safePageNum, safePageSize, list);
    }

    /**
     * 启用/禁用用户：status 0 禁用、1 启用。
     * 不允许把当前登录账号自己禁用，避免管理员锁死自己；更新 0 行视为用户不存在。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long operatorId, Long targetId, Integer status) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("状态只能是 0 或 1");
        }
        if (operatorId != null && operatorId.equals(targetId) && status == 0) {
            throw new BusinessException("不能禁用当前登录账号");
        }
        Integer currentStatus = userMapper.selectStatusById(targetId);
        if (currentStatus == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
        if (currentStatus == 2 || currentStatus == 3) {
            throw new BusinessException("待审核或已驳回的商家账号，请使用通过/驳回操作");
        }
        int rows = userMapper.updateStatus(targetId, status);
        if (rows == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "用户不存在");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveStall(Long operatorId, Long targetId) {
        SysUser user = requireStall(targetId);
        if (user.getStatus() == null || (user.getStatus() != 2 && user.getStatus() != 3)) {
            throw new BusinessException("该账号不在待审核或已驳回状态");
        }
        userMapper.updateStatus(targetId, 1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectStall(Long operatorId, Long targetId, String reason) {
        SysUser user = requireStall(targetId);
        if (user.getStatus() == null || user.getStatus() != 2) {
            throw new BusinessException("该账号不在待审核状态");
        }
        userMapper.updateStatus(targetId, 3);
    }

    /** 审核对象必须是商家账号。 */
    private SysUser requireStall(Long targetId) {
        SysUser user = userMapper.selectById(targetId);
        if (user == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "账号不存在");
        }
        if (!RoleEnum.STALL.name().equals(user.getRole())) {
            throw new BusinessException("只有商家（档口）账号需要审核");
        }
        return user;
    }

    /** 仅当用户存在且 status=1 时视为可用。 */
    @Override
    public boolean isEnabled(Long userId) {
        Integer status = userMapper.selectStatusById(userId);
        return status != null && status == 1;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
