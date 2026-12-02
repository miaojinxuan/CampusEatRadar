package com.fugs.eat.mapper;

import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.dto.PickDTO;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.DishDetailVO;
import com.fugs.eat.vo.PickCandidateVO;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;

/**
 * 菜品查询、基础维护与评分字段更新。
 */
public interface DishMapper {

    /** 前台卡片查询，过滤条件与排序白名单见 XML。 */
    List<DishCardVO> selectCards(DishQueryDTO query);

    /** 相似菜品：共享标签优先，其次同档口。 */
    List<DishCardVO> selectSimilar(@Param("dishId") Long dishId, @Param("limit") int limit);

    /** 菜品详情 VO；visibleOnly 为 true 时同时要求档口处于启用状态。 */
    DishDetailVO selectDetail(@Param("id") Long id, @Param("visibleOnly") boolean visibleOnly);

    /** 按 id 查未删除菜品。 */
    Dish selectById(@Param("id") Long id);

    /** 新增菜品，回填主键。 */
    int insert(Dish dish);

    /** 全量更新基础字段，不触碰评分类字段。 */
    int update(Dish dish);

    /** 上架/下架状态切换。 */
    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /** 只更新逗号标签串，用于标签勾选后与 tag_rel 保持一致。 */
    int updateTags(@Param("id") Long id, @Param("tags") String tags);

    /**
     * 只允许 M4 ScoreService 调用：全量重算后的 5 个评分类字段。
     */
    int updateScore(@Param("id") Long id,
                    @Param("scoreSum") Integer scoreSum,
                    @Param("scoreCnt") Integer scoreCnt,
                    @Param("avgScore") BigDecimal avgScore,
                    @Param("bayesScore") BigDecimal bayesScore);

    /** 全站重算用：只取 id / meal_type / stall_id。 */
    List<Dish> selectAllForScore();

    /** 摇一摇候选集：先按约束过滤，再交给加权轮盘。 */
    List<PickCandidateVO> selectPickCandidates(@Param("q") PickDTO q,
                                               @Param("excludeIds") List<Long> excludeIds);

    /** 按 id 回放一餐组合的搭配菜（只用于展示）。 */
    List<PickCandidateVO> selectPickCandidatesByIds(@Param("ids") List<Long> ids);

    /** 摇中后累加被选次数，用于热度榜。 */
    int increasePickCnt(@Param("id") Long id);

    /** 历史标签重建用：只取 id 与逗号标签串。 */
    List<Dish> selectTagSources();
}
