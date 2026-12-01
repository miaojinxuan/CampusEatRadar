package com.fugs.eat.mapper;

import com.fugs.eat.entity.FoodSpot;
import com.fugs.eat.vo.SpotVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * M11 校外宝藏投稿：状态流转、查重、合并迁移与投票计数。
 */
public interface FoodSpotMapper {

    /** 新增投稿，回填自增主键。 */
    int insert(FoodSpot spot);

    /** 按 id 查未删除投稿。 */
    FoodSpot selectById(@Param("id") Long id);

    /** 审核/合并前加行锁，阻止并发改状态。 */
    FoodSpot selectByIdForUpdate(@Param("id") Long id);

    /** 按规范化哈希查重，命中未删除记录即视为重复投稿。 */
    FoodSpot selectByDedupHash(@Param("dedupHash") String dedupHash);

    /** 待审核数量，用于后台红点。 */
    int countPending();

    /**
     * CAS 状态流转：仅当当前状态等于 fromStatus 才更新。
     *
     * @param fromStatus 期望的当前状态
     * @param toStatus   目标状态（1 发布 / 2 驳回 / 4 下线）
     * @return 受影响行数，0 表示状态已被其他操作改变
     */
    int updateStatus(@Param("id") Long id,
                     @Param("fromStatus") Integer fromStatus,
                     @Param("toStatus") Integer toStatus,
                     @Param("rejectReason") String rejectReason,
                     @Param("handlerId") Long handlerId);

    /**
     * 将来源投稿置为「已合并」并记录目标 id；仅待审/已发布可合并。
     *
     * @return 受影响行数，0 表示状态已变化
     */
    int updateMerged(@Param("id") Long id,
                     @Param("targetId") Long targetId,
                     @Param("handlerId") Long handlerId);

    /** 合并时把来源票数累加到目标。 */
    int addVoteCounts(@Param("id") Long id,
                      @Param("want") int want,
                      @Param("been") int been);

    /** 加一票「想吃」。 */
    int incrWant(@Param("id") Long id);

    /** 取消「想吃」，计数兜底不低于 0。 */
    int decrWant(@Param("id") Long id);

    /** 加一票「去过」。 */
    int incrBeen(@Param("id") Long id);

    /** 取消「去过」，计数兜底不低于 0。 */
    int decrBeen(@Param("id") Long id);

    /** 详情 VO，含提交者昵称。 */
    SpotVO selectDetail(@Param("id") Long id);

    /**
     * 公开列表（仅已发布），按 想看×2 + 吃过×3 的权重排序。
     *
     * @param category 分类，null 不过滤
     * @param areaType 区域，null 不过滤
     * @param keyword  店名/地址/地标模糊匹配，null 不过滤
     */
    List<SpotVO> selectPublished(@Param("category") Integer category,
                                 @Param("areaType") Integer areaType,
                                 @Param("keyword") String keyword);

    /** 我的投稿，含各状态，按提交时间倒序。 */
    List<SpotVO> selectMine(@Param("userId") Long userId);

    /** 后台列表，status 为 null 查全部，待审优先。 */
    List<SpotVO> selectAdminPage(@Param("status") Integer status);

    /** 投稿页联想：已发布中按关键词匹配并限制条数。 */
    List<SpotVO> searchPublished(@Param("keyword") String keyword, @Param("limit") int limit);

    /** 相似投稿候选（待审/已发布），用于提交前重复提示。 */
    List<SpotVO> selectSimilar(@Param("name") String name, @Param("limit") int limit);
}
