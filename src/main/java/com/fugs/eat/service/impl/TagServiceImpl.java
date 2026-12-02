package com.fugs.eat.service.impl;

import com.fugs.eat.algorithm.TagNormalizer;
import com.fugs.eat.common.cache.LocalCache;
import com.fugs.eat.common.constant.BuddyConstants;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.TagApplyDTO;
import com.fugs.eat.dto.TagSaveDTO;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.entity.Review;
import com.fugs.eat.entity.Tag;
import com.fugs.eat.entity.TagRel;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.ReviewMapper;
import com.fugs.eat.mapper.TagMapper;
import com.fugs.eat.mapper.TagRelMapper;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.service.TagService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.TagHotStatVO;
import com.fugs.eat.vo.TagVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 标签字典服务：查询、挂载、用户申请与后台维护。
 * <p>
 * 规范化规则见 {@link TagNormalizer}；同 scope 下 normalized_name 唯一。
 * 标签挂载只接受启用状态的标签，重复挂载幂等（数据库唯一键兜底）。
 * 用户申请新标签进入待审状态，每人每天最多 5 个。
 */
@Service
public class TagServiceImpl implements TagService {

    private static final long DAY = 24L * 60 * 60 * 1000;

    private final LocalCache<String, Integer> cache = new LocalCache<>();

    @Autowired
    private TagMapper tagMapper;

    @Autowired
    private TagRelMapper tagRelMapper;

    @Autowired
    private DishMapper dishMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private OperationLogService operationLogService;

    @Override
    public List<TagVO> listEnabled(Integer scope) {
        return decorateTags(tagMapper.selectEnabled(scope));
    }

    @Override
    public List<TagVO> hot(int limit) {
        return decorateTags(tagMapper.selectHot(Math.min(Math.max(limit, 1), 20)));
    }

    @Override
    public List<TagVO> adminList(Integer status) {
        return decorateTags(tagMapper.selectAdminList(status));
    }

    @Override
    public List<TagVO> tagsOf(int targetType, Long targetId) {
        if (targetId == null) {
            return Collections.emptyList();
        }
        return decorateVoList(tagRelMapper.selectTagsByTarget(targetType, targetId));
    }

    @Override
    public Map<Long, List<TagVO>> tagsOfTargets(int targetType, Collection<Long> targetIds) {
        if (targetIds == null || targetIds.isEmpty()) {
            return Collections.emptyMap();
        }
        List<TagVO> rows = tagRelMapper.selectTagsByTargets(targetType, new ArrayList<>(targetIds));
        Map<Long, List<TagVO>> grouped = new LinkedHashMap<>();
        for (TagVO row : rows) {
            decorate(row);
            grouped.computeIfAbsent(row.getTargetId(), k -> new ArrayList<>()).add(row);
        }
        return grouped;
    }

    /**
     * 给业务对象挂标签。标签必须存在且启用；唯一键冲突视为已挂载，直接返回。
     * 新挂载成功后 use_count +1。
     */
    @Override
    public void attach(Long tagId, int targetType, Long targetId) {
        if (tagId == null || targetId == null) {
            throw new BusinessException("标签不能为空");
        }
        Tag tag = tagMapper.selectById(tagId);
        if (tag == null || tag.getStatus() == null || tag.getStatus() != 1) {
            throw new BusinessException("标签不存在或未启用");
        }
        TagRel rel = new TagRel();
        rel.setTagId(tagId);
        rel.setTargetType(targetType);
        rel.setTargetId(targetId);
        try {
            tagRelMapper.insert(rel);
            tagMapper.incrementUseCount(tagId, 1);
        } catch (DuplicateKeyException ignored) {
            // 已挂载，保持幂等
        }
    }

    /**
     * 整体替换标签：先记下旧标签，清空后按新集合挂载，最后只重算受影响标签的使用次数。
     * 非法标签或未启用标签会被跳过，不阻断业务保存。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncTags(int targetType, Long targetId, List<Long> tagIds) {
        if (targetId == null) {
            return;
        }
        Set<Long> affected = new LinkedHashSet<>();
        for (TagVO old : tagRelMapper.selectTagsByTarget(targetType, targetId)) {
            affected.add(old.getId());
        }
        tagRelMapper.deleteByTarget(targetType, targetId);
        if (tagIds != null) {
            for (Long tagId : new LinkedHashSet<>(tagIds)) {
                if (tagId == null) {
                    continue;
                }
                Tag tag = tagMapper.selectById(tagId);
                if (tag == null || tag.getStatus() == null || tag.getStatus() != 1) {
                    continue;
                }
                TagRel rel = new TagRel();
                rel.setTagId(tagId);
                rel.setTargetType(targetType);
                rel.setTargetId(targetId);
                try {
                    tagRelMapper.insert(rel);
                } catch (DuplicateKeyException ignored) {
                    // 同一标签重复提交，忽略
                }
                affected.add(tagId);
            }
        }
        for (Long tagId : affected) {
            tagMapper.updateUseCount(tagId, tagRelMapper.countByTagId(tagId));
        }
    }

    /**
     * 菜品角色：清空该菜品原有标签（口味串已废弃），只保留一个 scope=6 的角色标签。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void syncDishRole(Long dishId, Long roleTagId) {
        if (dishId == null) {
            return;
        }
        Tag role = null;
        if (roleTagId != null) {
            role = tagMapper.selectById(roleTagId);
            if (role == null || role.getScope() == null
                    || role.getScope() != BuddyConstants.TAG_SCOPE_DISH_ROLE
                    || role.getStatus() == null || role.getStatus() != 1) {
                throw new BusinessException("请选择正确的菜品角色");
            }
        }
        Set<Long> affected = new LinkedHashSet<>();
        for (TagVO old : tagRelMapper.selectTagsByTarget(BuddyConstants.TARGET_TYPE_DISH, dishId)) {
            affected.add(old.getId());
        }
        tagRelMapper.deleteByTarget(BuddyConstants.TARGET_TYPE_DISH, dishId);
        if (role != null) {
            TagRel rel = new TagRel();
            rel.setTagId(role.getId());
            rel.setTargetType(BuddyConstants.TARGET_TYPE_DISH);
            rel.setTargetId(dishId);
            try {
                tagRelMapper.insert(rel);
            } catch (DuplicateKeyException ignored) {
                // 唯一键兜底，重复提交视为成功
            }
            affected.add(role.getId());
        }
        for (Long tagId : affected) {
            tagMapper.updateUseCount(tagId, tagRelMapper.countByTagId(tagId));
        }
    }

    /**
     * 按名称取启用标签；不存在则新建并直接启用（用于评价预设标签与历史重建）。
     * 名称非法、或同名标签处于待审/禁用时返回 null，交由调用方跳过。
     */    @Override
    public Long findOrCreateEnabled(String name, int scope) {
        String trimmed = trimToNull(name);
        if (trimmed == null || trimmed.length() > 10) {
            return null;
        }
        String normalized = TagNormalizer.normalize(trimmed);
        if (normalized == null) {
            return null;
        }
        int safeScope = scope >= 1 && scope <= 4 ? scope : 4;
        Tag existing = tagMapper.selectByScopeAndName(safeScope, normalized);
        if (existing != null) {
            return existing.getStatus() != null && existing.getStatus() == 1 ? existing.getId() : null;
        }
        Tag tag = new Tag();
        tag.setName(trimmed);
        tag.setNormalizedName(normalized);
        tag.setScope(safeScope);
        tag.setStatus(1);
        tag.setUseCount(0);
        tag.setHotScore(0);
        try {
            tagMapper.insert(tag);
            return tag.getId();
        } catch (DuplicateKeyException e) {
            Tag again = tagMapper.selectByScopeAndName(safeScope, normalized);
            return again != null && again.getStatus() != null && again.getStatus() == 1
                    ? again.getId() : null;
        }
    }

    /**
     * 历史标签重建：扫描 dish.tags（口味，scope=2）与 review.tags（通用，scope=4），
     * 逐项建标签并挂到对应对象；重复执行不会重复插入（uk_tag_target 兜底）。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int rebuildLegacy() {
        int linked = 0;
        for (Dish dish : dishMapper.selectTagSources()) {
            if (dish.getId() == null) {
                continue;
            }
            for (String name : TagNormalizer.split(dish.getTags())) {
                Long tagId = findOrCreateEnabled(name, 2);
                if (tagId != null) {
                    attach(tagId, BuddyConstants.TARGET_TYPE_DISH, dish.getId());
                    linked++;
                }
            }
        }
        for (Review review : reviewMapper.selectTagSources()) {
            if (review.getId() == null) {
                continue;
            }
            for (String name : TagNormalizer.split(review.getTags())) {
                Long tagId = findOrCreateEnabled(name, 4);
                if (tagId != null) {
                    attach(tagId, BuddyConstants.TARGET_TYPE_REVIEW, review.getId());
                    linked++;
                }
            }
        }
        return linked;
    }

    /**
     * 用户申请新标签（待审）。同 scope 已启用则直接复用，已待审则提示等待，
     * 已禁用则拒绝。每人每天最多 5 个。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long apply(TagApplyDTO dto, LoginUserVO user) {
        if (user == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        int count = cache.increment("tag:apply:" + user.getId(), DAY);
        if (count > 5) {
            throw new BusinessException(ResultCode.TOO_MANY_REQUESTS.getCode(),
                    "今天提交的标签已达上限（每天最多 5 个）");
        }
        if (dto == null) {
            throw new BusinessException("请填写标签名");
        }
        String name = trimToNull(dto.getName());
        if (name == null || name.length() > 10) {
            throw new BusinessException("标签名需为 1~10 个字");
        }
        String normalized = TagNormalizer.normalize(name);
        if (normalized == null) {
            throw new BusinessException("标签名不能只包含符号");
        }
        int scope = dto.getScope() == null ? 4 : dto.getScope();
        if (scope < 1 || scope > 4) {
            throw new BusinessException("请选择正确的标签分类");
        }
        Tag existing = tagMapper.selectByScopeAndName(scope, normalized);
        if (existing != null) {
            if (existing.getStatus() != null && existing.getStatus() == 1) {
                return existing.getId();
            }
            if (existing.getStatus() != null && existing.getStatus() == 0) {
                throw new BusinessException("这个标签已提交过，正在等待审核");
            }
            throw new BusinessException("这个标签已被禁用");
        }
        Tag tag = new Tag();
        tag.setName(name);
        tag.setNormalizedName(normalized);
        tag.setScope(scope);
        tag.setStatus(0);
        tag.setUseCount(0);
        tag.setHotScore(0);
        try {
            tagMapper.insert(tag);
        } catch (DuplicateKeyException e) {
            throw new BusinessException("这个标签已提交过，正在等待审核");
        }
        return tag.getId();
    }

    /**
     * 后台保存：id 为空新增（默认启用），否则改名/改 scope/改状态。
     * 改名需重新规范化并检查同 scope 冲突。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void adminSave(TagSaveDTO dto, LoginUserVO operator, String ip) {
        if (dto == null) {
            throw new BusinessException("请填写标签信息");
        }
        String name = trimToNull(dto.getName());
        if (name == null || name.length() > 10) {
            throw new BusinessException("标签名需为 1~10 个字");
        }
        String normalized = TagNormalizer.normalize(name);
        if (normalized == null) {
            throw new BusinessException("标签名不能只包含符号");
        }
        int scope = dto.getScope() == null ? 4 : dto.getScope();
        if (scope < 1 || scope > 4) {
            throw new BusinessException("请选择正确的标签分类");
        }
        Tag duplicate = tagMapper.selectByScopeAndName(scope, normalized);
        if (dto.getId() == null) {
            if (duplicate != null) {
                throw new BusinessException("同分类下已有该标签，可直接启用或合并");
            }
            Tag tag = new Tag();
            tag.setName(name);
            tag.setNormalizedName(normalized);
            tag.setScope(scope);
            tag.setStatus(dto.getStatus() == null ? 1 : dto.getStatus());
            tag.setUseCount(0);
            tag.setHotScore(0);
            tagMapper.insert(tag);
            operationLogService.record("标签", "新增", tag.getId(), name, operator, ip);
            return;
        }
        Tag existing = tagMapper.selectById(dto.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "标签不存在");
        }
        if (duplicate != null && !duplicate.getId().equals(existing.getId())) {
            throw new BusinessException("同分类下已有同名标签，请使用合并");
        }
        tagMapper.updateName(existing.getId(), name, normalized);
        if (dto.getStatus() != null) {
            if (dto.getStatus() < 0 || dto.getStatus() > 2) {
                throw new BusinessException("标签状态不合法");
            }
            tagMapper.updateStatus(existing.getId(), dto.getStatus());
        }
        operationLogService.record("标签", "修改", existing.getId(), name, operator, ip);
    }

    /**
     * 合并标签：把源标签的关联迁移到目标标签，重复关联忽略；随后删除源标签并重算目标使用数。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void merge(Long sourceId, Long targetId, LoginUserVO operator, String ip) {
        if (sourceId == null || targetId == null || sourceId.equals(targetId)) {
            throw new BusinessException("请选择两个不同的标签");
        }
        Tag source = tagMapper.selectById(sourceId);
        Tag target = tagMapper.selectById(targetId);
        if (source == null || target == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "标签不存在");
        }
        for (TagRel rel : tagRelMapper.selectByTagId(sourceId)) {
            TagRel moved = new TagRel();
            moved.setTagId(targetId);
            moved.setTargetType(rel.getTargetType());
            moved.setTargetId(rel.getTargetId());
            try {
                tagRelMapper.insert(moved);
            } catch (DuplicateKeyException ignored) {
                // 目标已有同一关联，跳过
            }
        }
        tagRelMapper.deleteByTagId(sourceId);
        tagMapper.deleteById(sourceId);
        tagMapper.updateUseCount(targetId, tagRelMapper.countByTagId(targetId));
        operationLogService.record("标签", "合并",
                targetId, source.getName() + " → " + target.getName(), operator, ip);
    }

    /**
     * 重算热门分：hot = 近 7 天新增关联数×2 + 累计使用数。返回处理的标签数。
     */
    @Override
    public int recalcHot() {
        Map<Long, Integer> recent = new HashMap<>();
        for (TagHotStatVO stat : tagMapper.selectRecentUsage()) {
            recent.put(stat.getTagId(), stat.getCnt() == null ? 0 : stat.getCnt());
        }
        List<Tag> tags = tagMapper.selectAll();
        for (Tag tag : tags) {
            int use = tag.getUseCount() == null ? 0 : tag.getUseCount();
            int hot = recent.getOrDefault(tag.getId(), 0) * 2 + use;
            tagMapper.updateHotScore(tag.getId(), hot);
        }
        return tags.size();
    }

    private List<TagVO> decorateTags(List<Tag> rows) {
        List<TagVO> result = new ArrayList<>();
        if (rows == null) {
            return result;
        }
        for (Tag tag : rows) {
            TagVO vo = new TagVO();
            vo.setId(tag.getId());
            vo.setName(tag.getName());
            vo.setScope(tag.getScope());
            vo.setStatus(tag.getStatus());
            vo.setUseCount(tag.getUseCount());
            vo.setHotScore(tag.getHotScore());
            decorate(vo);
            result.add(vo);
        }
        return result;
    }

    private List<TagVO> decorateVoList(List<TagVO> rows) {
        if (rows != null) {
            for (TagVO row : rows) {
                decorate(row);
            }
        }
        return rows == null ? new ArrayList<>() : rows;
    }

    private void decorate(TagVO vo) {
        if (vo == null) {
            return;
        }
        vo.setScopeDesc(BuddyConstants.tagScopeDesc(vo.getScope()));
        vo.setStatusDesc(BuddyConstants.tagStatusDesc(vo.getStatus()));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
