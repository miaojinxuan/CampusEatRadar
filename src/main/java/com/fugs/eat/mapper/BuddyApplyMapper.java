package com.fugs.eat.mapper;

import com.fugs.eat.entity.BuddyApply;
import com.fugs.eat.vo.BuddyApplyVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 搭子加入申请。
 */
public interface BuddyApplyMapper {

    int insert(BuddyApply apply);

    BuddyApply selectById(@Param("id") Long id);

    BuddyApply selectByPostAndUser(@Param("postId") Long postId,
                                   @Param("userId") Long userId);

    List<BuddyApplyVO> selectByPost(@Param("postId") Long postId);

    /** 是否已通过：站内信读写权限判定。 */
    int countApproved(@Param("postId") Long postId, @Param("userId") Long userId);

    int audit(@Param("id") Long id,
              @Param("fromStatus") int fromStatus,
              @Param("toStatus") int toStatus);
}
