package com.fugs.eat.service.impl;

import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.mapper.CanteenMapper;
import com.fugs.eat.mapper.StallMapper;
import com.fugs.eat.service.MerchantStallService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

/**
 * 商家自助店铺：食堂由账号锁定，新店铺默认停用待管理员启用。
 */
@Service
public class MerchantStallServiceImpl implements MerchantStallService {

    private static final List<String> CATEGORIES = Collections.unmodifiableList(Arrays.asList(
            "盖饭", "面食", "麻辣烫", "小炒", "小吃", "轻食",
            "早餐", "饮品", "烧烤", "夜宵", "其他"));

    @Autowired
    private StallMapper stallMapper;

    @Autowired
    private CanteenMapper canteenMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Override
    public Stall myStall(LoginUserVO operator) {
        requireMerchant(operator);
        if (operator.getStallId() == null) {
            return null;
        }
        return stallMapper.selectById(operator.getStallId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long saveMyStall(LoginUserVO operator, Stall form, String ip) {
        requireMerchant(operator);
        if (form == null) {
            throw new BusinessException("店铺信息不能为空");
        }
        // 食堂只取登录账号绑定的值，忽略表单里的任何食堂参数
        Integer canteenId = operator.getCanteenId();
        if (canteenId == null) {
            throw new BusinessException("当前账号未绑定食堂，请联系管理员重新发放邀请码");
        }
        Canteen canteen = canteenMapper.selectById(canteenId);
        if (canteen == null || canteen.getStatus() == null || canteen.getStatus() != 1) {
            throw new BusinessException("所属食堂不存在或已停用，请联系管理员");
        }

        String name = trim(form.getName());
        if (name == null || name.isEmpty()) {
            throw new BusinessException("店铺名称不能为空");
        }
        if (name.length() > 40) {
            throw new BusinessException("店铺名称最多 40 个字");
        }
        Integer floorNo = form.getFloorNo();
        if (floorNo == null || floorNo < 1 || floorNo > 20) {
            throw new BusinessException("楼层需在 1-20 之间");
        }
        String category = trim(form.getCategory());
        if (category == null || !CATEGORIES.contains(category)) {
            throw new BusinessException("店铺分类不合法");
        }
        String description = trim(form.getDescription());
        if (description != null && description.length() > 200) {
            throw new BusinessException("店铺简介最多 200 个字");
        }

        Stall entity = new Stall();
        entity.setCanteenId(canteenId);
        entity.setFloorNo(floorNo);
        entity.setName(name);
        entity.setCategory(category);
        entity.setDescription(description);

        // 已有店铺 = 编辑；否则新建
        Long myStallId = operator.getStallId();
        boolean isNew = myStallId == null;
        Stall existing = null;
        if (!isNew) {
            existing = stallMapper.selectById(myStallId);
            if (existing == null) {
                throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "原店铺不存在");
            }
            if (!canteenId.equals(existing.getCanteenId())) {
                throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能维护本食堂内的店铺");
            }
        }

        if (stallMapper.countSameName(canteenId, floorNo, name, isNew ? null : myStallId) > 0) {
            throw new BusinessException("同一食堂同一楼层已有同名店铺");
        }

        Long stallId;
        if (isNew) {
            // 新上传店铺默认停用，管理员启用后上线
            entity.setStatus(0);
            entity.setSort(0);
            stallMapper.insert(entity);
            stallId = entity.getId();
            // 双向绑定：店铺负责人 = 当前商家，商家 stall_id = 新店铺
            stallMapper.updateManager(stallId, operator.getId());
            stallMapper.updateUserStall(operator.getId(), stallId);
            operationLogService.record("stall", "merchant_create", stallId,
                    "商家自助上传店铺：" + canteen.getName() + " " + floorNo + "F " + name
                            + "（待管理员启用）", operator, ip);
        } else {
            entity.setId(myStallId);
            // 编辑不改变启停与排序，避免 NOT NULL 字段被置空
            entity.setStatus(existing.getStatus());
            entity.setSort(existing.getSort());
            stallMapper.update(entity);
            stallId = myStallId;
            operationLogService.record("stall", "merchant_update", stallId,
                    "商家修改店铺：" + canteen.getName() + " " + floorNo + "F " + name,
                    operator, ip);
        }
        return stallId;
    }

    private void requireMerchant(LoginUserVO operator) {
        if (operator == null || operator.getId() == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (!RoleEnum.STALL.name().equals(operator.getRole())) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "仅商家账号可管理店铺");
        }
    }

    private String trim(String value) {
        return value == null ? null : value.trim();
    }
}
