package com.fugs.eat.mapper;

import com.fugs.eat.entity.DriftBottle;
import com.fugs.eat.vo.BottleVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 漂流瓶：投瓶、分发候选、今日捞取、我的、后台列表与过期清理。
 */
public interface DriftBottleMapper {

    int insert(DriftBottle bottle);

    DriftBottle selectById(@Param("id") Long id);

    /** 回应/审核时锁行，避免并发突破 5 条上限。 */
    DriftBottle selectByIdForUpdate(@Param("id") Long id);

    /** 只取菜品的档口/食堂，用于投瓶时固化位置。 */
    BottleVO selectDishSpot(@Param("dishId") Long dishId);

    BottleVO selectDetail(@Param("id") Long id);

    /** 分发候选：漂流中、未过期、非本人、未被本人捞过、举报 <3。 */
    List<BottleVO> selectCandidates(@Param("userId") Long userId,
                                    @Param("now") LocalDateTime now,
                                    @Param("limit") int limit);

    List<BottleVO> selectTodayPicked(@Param("userId") Long userId, @Param("date") LocalDate date);

    List<BottleVO> selectMine(@Param("userId") Long userId);

    List<BottleVO> selectRepliedByUser(@Param("userId") Long userId);

    int auditStatus(@Param("id") Long id,
                    @Param("from") Integer from,
                    @Param("target") Integer target,
                    @Param("reason") String reason);

    /** 作者申诉：已下线 → 待审，并记录申诉来源。 */
    int appealToPending(@Param("id") Long id, @Param("userId") Long userId);

    /** 复判后回写风险分。 */
    int updateRisk(@Param("id") Long id,
                   @Param("riskScore") Integer riskScore,
                   @Param("source") Integer source);

    int closeByAuthor(@Param("id") Long id, @Param("userId") Long userId);

    int incrementReplyCnt(@Param("id") Long id);

    int incrementReportCnt(@Param("id") Long id);

    /** 到期漂流的瓶子统一标记过期。 */
    int closeExpired(@Param("now") LocalDateTime now);

    /** 过期 30 天后清空正文，保留行用于审计。 */
    int clearExpiredContent(@Param("before") LocalDateTime before);

    List<BottleVO> selectAdminList(@Param("status") Integer status, @Param("keyword") String keyword);

    int countByStatus(@Param("status") Integer status);
}
