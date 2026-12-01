package com.fugs.eat.mapper;

import com.fugs.eat.entity.BuddyPost;
import com.fugs.eat.vo.BuddyPostVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 搭子招募帖读写。
 */
public interface BuddyPostMapper {

    int insert(BuddyPost post);

    BuddyPost selectById(@Param("id") Long id);

    /** 详情：联表取发起人昵称与信用分。 */
    BuddyPostVO selectDetail(@Param("id") Long id);

    List<BuddyPostVO> selectRecruiting(@Param("tagId") Long tagId,
                                       @Param("activityType") Integer activityType,
                                       @Param("keyword") String keyword);

    List<BuddyPostVO> selectMine(@Param("userId") Long userId);

    List<BuddyPostVO> selectApplied(@Param("userId") Long userId);

    List<BuddyPostVO> selectAdminPage(@Param("status") Integer status);

    int countPending();

    /** CAS 状态流转：仅当仍处于 fromStatus 时更新。 */
    int updateStatus(@Param("id") Long id,
                     @Param("fromStatus") Integer fromStatus,
                     @Param("toStatus") Integer toStatus,
                     @Param("reason") String reason);

    int closeByOwner(@Param("id") Long id, @Param("userId") Long userId);

    int incrJoined(@Param("id") Long id);

    /** 满员置为 2；条件里再次判断人数，避免并发多通过。 */
    int markFull(@Param("id") Long id);

    int closeExpired();

    /** 当前用户兴趣标签：自己发布 + 自己申请过的帖子所用标签。 */
    List<Long> selectViewerTagIds(@Param("userId") Long userId);

    /** 当前用户最常参与的活动类型，用于“同活动类型”加分。 */
    Integer selectPreferredActivity(@Param("userId") Long userId);

    /** 当前用户最常约的菜品，用于“同菜品”加分。 */
    Long selectPreferredDish(@Param("userId") Long userId);
}
