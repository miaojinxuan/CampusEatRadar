package com.fugs.eat.service;

import com.fugs.eat.dto.TagApplyDTO;
import com.fugs.eat.dto.TagSaveDTO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.TagVO;

import java.util.Collection;
import java.util.List;
import java.util.Map;

/**
 * 标签字典：查询、挂载、申请、后台维护与热门重算。
 */
public interface TagService {

    /** 启用标签；scope 为空查全部。 */
    List<TagVO> listEnabled(Integer scope);

    /** 热门标签 Top N，只含启用状态。 */
    List<TagVO> hot(int limit);

    List<TagVO> adminList(Integer status);

    List<TagVO> tagsOf(int targetType, Long targetId);

    /** 批量取标签，key 为 target_id；targetIds 为空时返回空 Map。 */
    Map<Long, List<TagVO>> tagsOfTargets(int targetType, Collection<Long> targetIds);

    /** 给业务对象挂标签：标签必须启用，重复挂载幂等。 */
    void attach(Long tagId, int targetType, Long targetId);

    /** 整体替换某个业务对象的标签：先清空再按 tagIds 挂载，并回算使用次数。 */
    void syncTags(int targetType, Long targetId, List<Long> tagIds);

    /** 设置菜品角色：清空该菜品的全部标签，只保留一个 scope=6 的角色标签。 */
    void syncDishRole(Long dishId, Long roleTagId);

    /** 按名称取启用标签，不存在则新建并直接启用；名称非法或已存在但未启用时返回 null。 */
    Long findOrCreateEnabled(String name, int scope);

    /** 把历史 dish.tags / review.tags 逗号串重建为标签关联，幂等；返回新增关联数。 */
    int rebuildLegacy();

    /** 用户申请新标签（待审），返回标签 id；已启用则直接返回。 */
    Long apply(TagApplyDTO dto, LoginUserVO user);

    void adminSave(TagSaveDTO dto, LoginUserVO operator, String ip);

    /** 合并：源标签的关联迁移到目标标签后删除源标签。 */
    void merge(Long sourceId, Long targetId, LoginUserVO operator, String ip);

    /** 重算热门分：近 7 天关联数×2 + 累计使用数。 */
    int recalcHot();
}
