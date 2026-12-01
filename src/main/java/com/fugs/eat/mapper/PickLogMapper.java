package com.fugs.eat.mapper;

import com.fugs.eat.entity.PickLog;
import com.fugs.eat.vo.PickResultVO;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDate;
import java.util.List;

public interface PickLogMapper {

    int insert(PickLog log);

    PickLog selectById(@Param("id") Long id);

    /** req_id 幂等：命中重复键后按用户 + 请求号返回同一结果。 */
    PickResultVO selectResultByReqId(@Param("userId") Long userId, @Param("reqId") String reqId);

    List<PickResultVO> selectToday(@Param("userId") Long userId);

    /** 连续天数计算：近 60 天有记录的日期，倒序。 */
    List<LocalDate> selectPickDates(@Param("userId") Long userId);

    /** 近 N 小时已摇中的菜品，用于去重。 */
    List<Long> selectRecentDishIds(@Param("userId") Long userId, @Param("hours") int hours);

    /** 近 N 天标记“不喜欢”的菜品，不进候选集。 */
    List<Long> selectDislikedDishIds(@Param("userId") Long userId, @Param("days") int days);

    /** 用户累计食签次数，个人中心展示用。 */
    int countByUser(@Param("userId") Long userId);

    /** Dashboard 今日食签数。 */
    int countToday();

    int markEaten(@Param("id") Long id, @Param("userId") Long userId);

    int updateFeedback(@Param("id") Long id,
                       @Param("userId") Long userId,
                       @Param("feedback") Integer feedback);
}
