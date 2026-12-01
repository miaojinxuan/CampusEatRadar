package com.fugs.eat.mapper;

import com.fugs.eat.entity.MealLog;
import com.fugs.eat.vo.DayStatVO;
import com.fugs.eat.vo.MealLogVO;
import com.fugs.eat.vo.QuickMealVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * M12 记餐：写入、幂等查询、按日/区间汇总与常吃快捷。
 */
public interface MealLogMapper {

    /** 新增记录，回填主键；uk_user_client 冲突时由 Service 转为幂等返回。 */
    int insert(MealLog log);

    /** 幂等查询：同一用户同一 clientId 只返回一条。 */
    MealLog selectByClientId(@Param("userId") Long userId, @Param("clientId") String clientId);

    /** 删除本人记录；返回 0 表示记录不存在或不属于该用户。 */
    int deleteByIdAndUser(@Param("id") Long id, @Param("userId") Long userId);

    /** 某日全部记餐，按餐次、写入顺序排列。 */
    List<MealLogVO> selectByUserAndDate(@Param("userId") Long userId, @Param("date") String date);

    /** 区间内按日聚合，只返回有记录的日期。 */
    List<DayStatVO> selectDayTotals(@Param("userId") Long userId,
                                    @Param("start") String start,
                                    @Param("end") String end);

    /** 常吃/最近：按最近记餐时间倒序，只取仍存在营养数据的菜品。 */
    List<QuickMealVO> selectRecentDishes(@Param("userId") Long userId, @Param("limit") int limit);
}
