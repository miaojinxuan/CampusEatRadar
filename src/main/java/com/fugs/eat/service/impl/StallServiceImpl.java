package com.fugs.eat.service.impl;

import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.mapper.CanteenMapper;
import com.fugs.eat.mapper.StallMapper;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.service.StallService;
import com.fugs.eat.vo.AdminStallVO;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 档口管理：只维护 stall 主数据，不新建表。
 *
 * <p>负责人通过 stall.manager_id 与 sys_user.stall_id 双向维护：
 * 一个 STALL 账号只属于一个档口，换绑时先清旧关系再写新关系。</p>
 */
@Service
public class StallServiceImpl implements StallService {

    /** 与档口分类保持一致的固定枚举，避免前端自由输入导致类型归并失效。 */
    private static final List<String> CATEGORIES = Collections.unmodifiableList(Arrays.asList(
            "盖饭", "面食", "麻辣烫", "小炒", "小吃", "轻食", "早餐", "饮品", "烧烤", "夜宵", "其他"));

    @Autowired
    private StallMapper stallMapper;

    @Autowired
    private CanteenMapper canteenMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Override
    public List<AdminStallVO> list(String keyword, Integer canteenId, Integer status) {
        String kw = trim(keyword);
        if (kw != null && kw.isEmpty()) {
            kw = null;
        }
        Integer safeStatus = status != null && (status == 0 || status == 1) ? status : null;
        return stallMapper.selectAdminList(kw, canteenId, safeStatus);
    }

    @Override
    public Stall get(Long id) {
        return id == null ? null : stallMapper.selectById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(Stall form, LoginUserVO operator, String ip) {
        if (form == null) {
            throw new BusinessException("档口信息不能为空");
        }
        String name = trim(form.getName());
        if (name == null || name.isEmpty()) {
            throw new BusinessException("档口名称不能为空");
        }
        if (name.length() > 40) {
            throw new BusinessException("档口名称最多 40 个字");
        }

        Integer canteenId = form.getCanteenId();
        if (canteenId == null) {
            throw new BusinessException("请选择所属食堂");
        }
        Canteen canteen = canteenMapper.selectById(canteenId);
        if (canteen == null) {
            throw new BusinessException("所属食堂不存在");
        }
        if (canteen.getStatus() == null || canteen.getStatus() != 1) {
            throw new BusinessException("所属食堂已停用，不能新增或调整档口");
        }

        Integer floorNo = form.getFloorNo();
        if (floorNo == null || floorNo < 1 || floorNo > 20) {
            throw new BusinessException("楼层需在 1-20 之间");
        }

        String category = trim(form.getCategory());
        if (category == null || !CATEGORIES.contains(category)) {
            throw new BusinessException("档口分类不合法");
        }

        String description = trim(form.getDescription());
        if (description != null && description.length() > 200) {
            throw new BusinessException("档口简介最多 200 个字");
        }

        int sort = form.getSort() == null ? 0 : form.getSort();
        if (sort < 0 || sort > 9999) {
            throw new BusinessException("排序值需在 0-9999 之间");
        }

        int status = form.getStatus() != null && form.getStatus() == 0 ? 0 : 1;

        Stall entity = new Stall();
        entity.setCanteenId(canteenId);
        entity.setFloorNo(floorNo);
        entity.setName(name);
        entity.setCategory(category);
        entity.setDescription(description);
        entity.setStatus(status);
        entity.setSort(sort);

        if (form.getId() == null) {
            if (stallMapper.countSameName(canteenId, floorNo, name, null) > 0) {
                throw new BusinessException("同一食堂同一楼层已有同名档口");
            }
            stallMapper.insert(entity);
            operationLogService.record("stall", "create", entity.getId(),
                    "新增档口：" + canteen.getName() + " " + floorNo + "F " + name, operator, ip);
            return entity.getId();
        }

        Stall existing = stallMapper.selectById(form.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "档口不存在");
        }
        if (stallMapper.countSameName(canteenId, floorNo, name, form.getId()) > 0) {
            throw new BusinessException("同一食堂同一楼层已有同名档口");
        }
        entity.setId(form.getId());
        stallMapper.update(entity);
        operationLogService.record("stall", "update", entity.getId(),
                "编辑档口：" + canteen.getName() + " " + floorNo + "F " + name, operator, ip);
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status, LoginUserVO operator, String ip) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("档口状态不合法");
        }
        Stall existing = stallMapper.selectById(id);
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "档口不存在");
        }
        stallMapper.updateStatus(id, status);
        operationLogService.record("stall", status == 1 ? "enable" : "disable", id,
                (status == 1 ? "启用档口：" : "停用档口：") + existing.getName(), operator, ip);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void bindManager(Long id, Long managerId, LoginUserVO operator, String ip) {
        Stall stall = stallMapper.selectById(id);
        if (stall == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "档口不存在");
        }

        Long previous = stall.getManagerId();
        if (managerId == null) {
            stallMapper.updateManager(id, null);
            if (previous != null) {
                stallMapper.updateUserStall(previous, null);
            }
            operationLogService.record("stall", "unbind", id,
                    "解绑负责人：" + stall.getName(), operator, ip);
            return;
        }

        SysUser user = stallMapper.selectUserById(managerId);
        if (user == null) {
            throw new BusinessException("负责人账号不存在");
        }
        if (!RoleEnum.STALL.name().equals(user.getRole())) {
            throw new BusinessException("只能绑定档口账号（STALL）");
        }
        if (user.getStatus() == null || user.getStatus() != 1) {
            throw new BusinessException("该账号已停用，不能作为负责人");
        }
        if (user.getStallId() != null && !user.getStallId().equals(id)) {
            throw new BusinessException("该账号已绑定其他档口，请先解绑");
        }

        if (previous != null && !previous.equals(managerId)) {
            stallMapper.updateUserStall(previous, null);
        }
        stallMapper.updateManager(id, managerId);
        stallMapper.updateUserStall(managerId, id);
        operationLogService.record("stall", "bind", id,
                "绑定负责人：" + stall.getName() + " → " + user.getNickname(), operator, ip);
    }

    @Override
    public List<SysUser> managerCandidates(Long stallId) {
        return stallMapper.selectManagerCandidates(stallId);
    }

    @Override
    public List<Canteen> canteens() {
        return canteenMapper.selectEnabled();
    }

    @Override
    public List<String> categories() {
        return CATEGORIES;
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
