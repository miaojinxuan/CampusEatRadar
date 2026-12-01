package com.fugs.eat.service.impl;

import com.fugs.eat.common.constant.AppConstant;
import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.enums.DishStatusEnum;
import com.fugs.eat.common.enums.MealTypeEnum;
import com.fugs.eat.common.enums.MeatTypeEnum;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.enums.SpicyLevelEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.converter.DishConverter;
import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.dto.DishSaveDTO;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.mapper.CanteenMapper;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.StallMapper;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.DishDetailVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.StallOptionVO;
import com.fugs.eat.vo.TagVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜品维护服务。
 *
 * <p>查询侧做分页收敛与视图装饰；写侧校验枚举、价格/热量区间与档口归属，
 * 并在事务内刷新受影响档口的聚合统计（菜品数、价格区间等）。</p>
 *
 * <p>权限边界：STALL 只能操作自己档口的菜品，ADMIN 及其他角色不受限（见 checkOwnership）。</p>
 */
@Service
public class DishServiceImpl implements DishService {

    /** 单价上限（元），与前端提示保持一致。 */
    private static final BigDecimal MAX_PRICE = new BigDecimal("9999");

    /** 导出单次上限，避免一次性拉全表撑爆内存。 */
    private static final int EXPORT_MAX_ROWS = 5000;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private CanteenMapper canteenMapper;

    @Autowired
    private StallMapper stallMapper;

    @Autowired
    private TagService tagService;

    /** 分页列表：页码/页大小做上下限收敛，关键字空白归一后传给 Mapper。 */
    @Override
    public PageResult<DishCardVO> list(DishQueryDTO query) {
        int pageNum = Math.max(query.getPageNum(), 1);
        int pageSize = Math.min(Math.max(query.getPageSize(), 1), AppConstant.MAX_PAGE_SIZE);
        query.setPageNum(pageNum);
        query.setPageSize(pageSize);
        query.setKeyword(trimToNull(query.getKeyword()));

        PageHelper.startPage(pageNum, pageSize);
        List<DishCardVO> rows = dishMapper.selectCards(query);
        PageInfo<DishCardVO> pageInfo = new PageInfo<>(rows);

        List<DishCardVO> list = new ArrayList<>(rows.size());
        for (DishCardVO row : rows) {
            list.add(DishConverter.decorate(row));
        }
        return PageResult.of(pageInfo.getTotal(), pageNum, pageSize, list);
    }

    /**
     * 导出用列表：忽略可见性过滤（含下架菜品），单次最多 EXPORT_MAX_ROWS 行。
     */
    @Override
    public List<DishCardVO> listForExport(DishQueryDTO query) {
        query.setVisibleOnly(false);
        query.setKeyword(trimToNull(query.getKeyword()));

        PageHelper.startPage(1, EXPORT_MAX_ROWS);
        List<DishCardVO> rows = dishMapper.selectCards(query);

        List<DishCardVO> list = new ArrayList<>(rows.size());
        for (DishCardVO row : rows) {
            list.add(DishConverter.decorate(row));
        }
        return list;
    }

    /** 前台详情：不存在或已下架统一返回 404，不区分以免泄露下架菜品信息。 */
    @Override
    public DishDetailVO detail(Long id) {
        DishDetailVO vo = dishMapper.selectDetail(id, true);
        if (vo == null || vo.getStatus() == null || vo.getStatus() == DishStatusEnum.OFF.getCode()) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在或已下架");
        }
        return DishConverter.decorate(vo);
    }

    /** 相似菜品：共享标签优先、其次同档口，最多 limit 条（上限 8）。 */
    @Override
    public List<DishCardVO> similar(Long dishId, int limit) {
        List<DishCardVO> result = new ArrayList<>();
        if (dishId == null) {
            return result;
        }
        int safeLimit = Math.min(Math.max(limit, 1), 8);
        for (DishCardVO row : dishMapper.selectSimilar(dishId, safeLimit)) {
            result.add(DishConverter.decorate(row));
        }
        return result;
    }

    /** 编辑前回显：允许查看下架菜品，但校验档口归属，防止越权读取别家数据。 */
    @Override
    public DishDetailVO detailForEdit(Long id, LoginUserVO operator) {
        DishDetailVO vo = dishMapper.selectDetail(id, false);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在");
        }
        checkOwnership(operator, vo.getStallId());
        return DishConverter.decorate(vo);
    }

    /** 下拉用食堂列表，只返回启用中的食堂。 */
    @Override
    public List<Canteen> listCanteens() {
        return canteenMapper.selectEnabled();
    }

    /** 下拉用档口列表，可按食堂过滤。 */
    @Override
    public List<StallOptionVO> listStalls(Integer canteenId) {
        return stallMapper.selectOptions(canteenId);
    }

    /**
     * 新增/修改菜品：校验枚举、价格与热量区间，并确认目标档口存在且启用。
     * 修改时同时校验原档口与新档口归属，防止“改到别人档口”；
     * 提交后刷新涉及档口的聚合统计（换档口时新旧两边都刷新）。
     *
     * @return 菜品主键
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long save(DishSaveDTO dto, LoginUserVO operator) {
        String name = trimToNull(dto.getName());
        if (name == null || name.length() < 2 || name.length() > 60) {
            throw new BusinessException("菜名需为 2-60 个字符");
        }
        if (dto.getPrice() == null
                || dto.getPrice().compareTo(BigDecimal.ZERO) <= 0
                || dto.getPrice().compareTo(MAX_PRICE) > 0) {
            throw new BusinessException("价格需在 0.01-9999 之间");
        }
        if (MealTypeEnum.fromCode(dto.getMealType()) == null) {
            throw new BusinessException("餐次不合法");
        }
        if (MeatTypeEnum.fromCode(dto.getMeatType()) == null) {
            throw new BusinessException("荤素类型不合法");
        }
        if (SpicyLevelEnum.fromCode(dto.getSpicyLevel()) == null) {
            throw new BusinessException("辣度不合法");
        }
        int status = dto.getStatus() == null ? DishStatusEnum.ON.getCode() : dto.getStatus();
        if (DishStatusEnum.fromCode(status) == null) {
            throw new BusinessException("菜品状态不合法");
        }
        if (dto.getKcalMin() != null && dto.getKcalMin() < 0
                || dto.getKcalMax() != null && dto.getKcalMax() < 0) {
            throw new BusinessException("热量不能为负数");
        }
        if (dto.getKcalMin() != null && dto.getKcalMax() != null && dto.getKcalMin() > dto.getKcalMax()) {
            throw new BusinessException("热量下限不能大于上限");
        }
        if (dto.getStallId() == null) {
            throw new BusinessException("请选择档口");
        }

        Stall stall = stallMapper.selectById(dto.getStallId());
        if (stall == null || stall.getStatus() == null || stall.getStatus() != 1) {
            throw new BusinessException("档口不存在或已停用");
        }
        checkOwnership(operator, dto.getStallId());

        Dish entity = new Dish();
        entity.setStallId(dto.getStallId());
        entity.setName(name);
        entity.setPrice(dto.getPrice());
        entity.setMealType(dto.getMealType());
        entity.setMeatType(dto.getMeatType());
        entity.setSpicyLevel(dto.getSpicyLevel());
        entity.setKcalMin(dto.getKcalMin());
        entity.setKcalMax(dto.getKcalMax());
        entity.setTags(trimToNull(dto.getTags()));
        entity.setAllergen(trimToNull(dto.getAllergen()));
        entity.setImageUrl(normalizeImageUrl(dto.getImageUrl()));
        entity.setDescription(trimToNull(dto.getDescription()));
        entity.setStatus(status);

        Long oldStallId = null;
        if (dto.getId() == null) {
            dishMapper.insert(entity);
        } else {
            Dish existing = dishMapper.selectById(dto.getId());
            if (existing == null) {
                throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在");
            }
            checkOwnership(operator, existing.getStallId());
            entity.setId(dto.getId());
            if (dishMapper.update(entity) == 0) {
                throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在");
            }
            oldStallId = existing.getStallId();
        }

        // 勾选了标签时整体替换关联，并把标签名回写到 tags 串，保证列表筛选与展示一致
        if (dto.getTagIds() != null && !dto.getTagIds().isEmpty()) {
            tagService.syncTags(BuddyConstants.TARGET_TYPE_DISH, entity.getId(), dto.getTagIds());
            String joined = joinTagNames(
                    tagService.tagsOf(BuddyConstants.TARGET_TYPE_DISH, entity.getId()));
            if (!joined.isEmpty()) {
                dishMapper.updateTags(entity.getId(), joined);
            }
        }

        stallMapper.refreshAggregate(entity.getStallId());
        if (oldStallId != null && !oldStallId.equals(entity.getStallId())) {
            stallMapper.refreshAggregate(oldStallId);
        }
        return entity.getId();
    }

    /** 上下架：只改状态并刷新档口聚合，不触碰其他字段。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long id, Integer status, LoginUserVO operator) {
        if (DishStatusEnum.fromCode(status) == null) {
            throw new BusinessException("菜品状态不合法");
        }
        Dish dish = dishMapper.selectById(id);
        if (dish == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在");
        }
        checkOwnership(operator, dish.getStallId());
        if (dishMapper.updateStatus(id, status) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在");
        }
        stallMapper.refreshAggregate(dish.getStallId());
    }

    /**
     * STALL 只能动自己档口的菜；ADMIN 不限。
     */    private void checkOwnership(LoginUserVO operator, Long stallId) {
        if (operator == null || !RoleEnum.STALL.name().equals(operator.getRole())) {
            return;
        }
        if (operator.getStallId() == null || !operator.getStallId().equals(stallId)) {
            throw new BusinessException(ResultCode.FORBIDDEN.getCode(), "只能维护自己档口的菜品");
        }
    }

    /** 标签名拼成逗号串，长度按 dish.tags 的 120 上限截断。 */
    private String joinTagNames(List<TagVO> tags) {
        StringBuilder sb = new StringBuilder();
        for (TagVO tag : tags) {
            if (tag == null || tag.getName() == null) {
                continue;
            }
            int addition = tag.getName().length() + (sb.length() > 0 ? 1 : 0);
            if (sb.length() + addition > 120) {
                break;
            }
            if (sb.length() > 0) {
                sb.append(',');
            }
            sb.append(tag.getName());
        }
        return sb.toString();
    }

    /**
     * 地址只允许站内 /upload、/static 前缀，且拒绝 ".."，
     * 防止路径穿越与把外部地址写进 img src。
     */
    private String normalizeImageUrl(String url) {
        String value = trimToNull(url);
        if (value == null) {
            return null;
        }
        if (value.length() > 255) {
            throw new BusinessException("图片地址过长");
        }
        boolean allowed = value.startsWith("/upload/") || value.startsWith("/static/");
        if (!allowed || value.contains("..")) {
            throw new BusinessException("图片地址不合法");
        }
        return value;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
