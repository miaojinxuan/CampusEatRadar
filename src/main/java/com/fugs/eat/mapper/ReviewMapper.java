package com.fugs.eat.mapper;

import com.fugs.eat.dto.ReviewScoreDTO;
import com.fugs.eat.entity.Review;
import com.fugs.eat.vo.AuditItemVO;
import com.fugs.eat.vo.ReviewVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜品评价：审核、软删/撤销、互动计数与评分样本查询。
 */
public interface ReviewMapper {

    /** 新增评价，审核与可见状态由 Service 决定。 */
    int insert(Review review);

    /** 按 id 查评价（含已软删）。 */
    Review selectById(@Param("id") Long id);

    /** 审核时锁行，防止两个管理员重复审核。 */
    Review selectByIdForUpdate(@Param("id") Long id);

    /** 同一用户同一菜品 N 小时内已提交的条数。 */
    int countRecent(@Param("userId") Long userId,
                    @Param("dishId") Long dishId,
                    @Param("hours") int hours);

    /** 作者软删，带 user_id 防越权；5 秒撤销窗口由 Service 校验。 */
    int softDelete(@Param("id") Long id, @Param("userId") Long userId);

    /** 撤销软删，仅能恢复本人 5 秒内的删除。 */
    int restore(@Param("id") Long id, @Param("userId") Long userId);

    /** 审核流转，仅待审(0)可更新，保证幂等。 */
    int updateAudit(@Param("id") Long id,
                    @Param("status") Integer status,
                    @Param("reason") String reason);

    /** 「有用」+1，仅已通过评价可累加。 */
    int increaseUseful(@Param("id") Long id);

    /** 当前有用数，用于回显或限流判断。 */
    int selectUsefulCount(@Param("id") Long id);

    /** 回复数 +1。 */
    int increaseReplyCnt(@Param("id") Long id);

    /** 用户未删除评价数。 */
    int countByUser(@Param("userId") Long userId);

    /** Dashboard 待审红点。 */
    int countPending();

    /** 管理员折叠 / 恢复展示，不改变审核状态。 */
    int updateVisibleStatus(@Param("id") Long id, @Param("visibleStatus") Integer visibleStatus);

    /** 管理员删除（不走作者 5 秒撤销限制）。 */
    int adminDelete(@Param("id") Long id);

    /** 申诉通过时恢复：清删除标记并恢复正常展示。 */
    int adminRestore(@Param("id") Long id);

    /** 某菜品所有有效评价的分数与时间，Java 侧做时间衰减。 */
    List<ReviewScoreDTO> selectScoresByDish(@Param("dishId") Long dishId);

    /** 同餐次有效评价均分，作为贝叶斯基准分 C。 */
    Double selectMealTypeAvg(@Param("mealType") Integer mealType);

    /** 菜品详情评价列表：审核通过且未折叠，置底排最后。 */
    List<ReviewVO> selectApprovedByDish(@Param("dishId") Long dishId);

    /** 我的评价，含 5 秒内已删记录与 can_restore 标记。 */
    List<ReviewVO> selectMine(@Param("userId") Long userId);

    /** 审核队列，status / source 为 null 查全部。 */
    List<AuditItemVO> selectAuditQueue(@Param("status") Integer status,
                                       @Param("source") Integer source);

    /** 作者申诉：驳回/屏蔽 → 待审。 */
    int appealToPending(@Param("id") Long id, @Param("userId") Long userId);

    /** 申诉通过：无论之前是驳回还是折叠，统一恢复为已通过。 */
    int approveAny(@Param("id") Long id);

    /** 历史标签重建用：只取 id 与逗号标签串。 */
    List<Review> selectTagSources();
}
