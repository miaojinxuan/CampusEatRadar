package com.fugs.eat.mapper;

import com.fugs.eat.dto.PickDTO;
import com.fugs.eat.vo.ActivityDayRowVO;
import com.fugs.eat.vo.ComboSourceRowVO;
import com.fugs.eat.vo.DishBriefVO;
import com.fugs.eat.vo.PulseEventRowVO;
import com.fugs.eat.vo.ReviewTrustRowVO;
import com.fugs.eat.vo.TasteNeighborRowVO;
import com.fugs.eat.vo.ThreeCardCandidateVO;
import com.fugs.eat.vo.UserDishRowVO;
import com.fugs.eat.vo.WishRowVO;
import com.fugs.eat.vo.WishTagRowVO;
import com.fugs.eat.vo.WrappedSummaryVO;
import com.fugs.eat.vo.WrappedTopCanteenVO;
import com.fugs.eat.vo.WrappedTopDishVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * M16 亮点功能只读聚合：食潮、组合榜、干饭日历。
 * 只做 SELECT，不写任何业务表；结果在 Service 层做纯函数计算。
 */
public interface HighlightMapper {

    /** 近 24 小时 / 7 天的行为按菜品与类型聚合，带平均时间差供衰减使用。 */
    List<PulseEventRowVO> selectPulseEvents();

    /** 按 ID 批量补菜名、价格、图片、档口与热量，避免逐条查询。 */
    List<DishBriefVO> selectDishBriefs(@Param("ids") List<Long> ids);

    /** 近 N 天 combo_ids 非空的摇中记录，Service 侧拆分组装。 */
    List<ComboSourceRowVO> selectComboRows(@Param("days") int days);

    /** 本人区间内的活跃日：记餐 / 摇中吃过 / 评价三类来源。 */
    List<ActivityDayRowVO> selectActivityDays(@Param("userId") Long userId,
                                              @Param("start") String start,
                                              @Param("end") String end);

    /** 三张卡候选集：在摇一摇条件基础上补充辣度、热量与蛋白质。 */
    List<ThreeCardCandidateVO> selectThreeCardCandidates(@Param("q") PickDTO q,
                                                         @Param("limit") int limit);

    /** 干饭 Wrapped 汇总：区间内记餐、评价、摇中与收藏的核心计数。 */
    WrappedSummaryVO selectWrappedSummary(@Param("userId") Long userId,
                                          @Param("start") String start,
                                          @Param("end") String end);

    /** 干饭 Wrapped 最常吃菜品 Top N。 */
    List<WrappedTopDishVO> selectWrappedTopDishes(@Param("userId") Long userId,
                                                  @Param("start") String start,
                                                  @Param("end") String end,
                                                  @Param("limit") int limit);

    /** 干饭 Wrapped 最常去食堂 Top N。 */
    List<WrappedTopCanteenVO> selectWrappedTopCanteens(@Param("userId") Long userId,
                                                       @Param("start") String start,
                                                       @Param("end") String end,
                                                       @Param("limit") int limit);

    /** 公开画像候选：hidden=0、confidence>=1、排除自己。 */
    List<TasteNeighborRowVO> selectPublicTasteProfiles(@Param("excludeUserId") Long excludeUserId,
                                                       @Param("limit") int limit);

    /** 批量取用户收藏/评价过的菜品，用于求共同菜品。 */
    List<UserDishRowVO> selectUserDishNames(@Param("ids") List<Long> ids);

    /** 许愿榜原始行：type=3、status=1；商家范围强制 stallId。 */
    List<WishRowVO> selectWishRows(@Param("days") int days, @Param("stallId") Long stallId);

    /** 许愿瓶标签，用于需求趋势统计。 */
    List<WishTagRowVO> selectWishTags(@Param("ids") List<Long> ids);

    /** 评价可信度计算行：风险分、反馈计数、信用分与账号年龄。 */
    List<ReviewTrustRowVO> selectReviewTrustRows(@Param("ids") List<Long> ids);
}
