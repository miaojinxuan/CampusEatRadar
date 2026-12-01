package com.fugs.eat.mapper;

import com.fugs.eat.entity.BuddyMessage;
import com.fugs.eat.vo.BuddyMessageVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 搭子站内信。
 */
public interface BuddyMessageMapper {

    int insert(BuddyMessage message);

    List<BuddyMessageVO> selectByPost(@Param("postId") Long postId);

    int markRead(@Param("postId") Long postId, @Param("userId") Long userId);
}
