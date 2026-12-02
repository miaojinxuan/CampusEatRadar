package com.fugs.eat.mapper;

import com.fugs.eat.entity.UserNotice;
import com.fugs.eat.vo.UserNoticeVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 站内通知：未读数、已读标记与增量拉取。
 */
public interface UserNoticeMapper {

    /** 发送通知，id 即后续补拉使用的 seq。 */
    int insert(UserNotice notice);

    /** 未读通知数。 */
    int countUnread(@Param("userId") Long userId);

    /** 单条已读，限定本人且未读。 */
    int markRead(@Param("id") Long id, @Param("userId") Long userId);

    /** 全部标记已读。 */
    int markAllRead(@Param("userId") Long userId);

    /** 最近 N 条通知，按 id 倒序。 */
    List<UserNoticeVO> selectLatest(@Param("userId") Long userId, @Param("limit") int limit);

    /** 断线补拉：返回 id > afterSeq 的通知，按 seq 升序。 */
    List<UserNoticeVO> selectAfter(@Param("userId") Long userId,
                                   @Param("afterSeq") long afterSeq,
                                   @Param("limit") int limit);

    /** 通知中心：按全部/未读统计总数。 */
    int countPage(@Param("userId") Long userId, @Param("onlyUnread") boolean onlyUnread);

    /** 通知中心分页，按 id 倒序。 */
    List<UserNoticeVO> selectPage(@Param("userId") Long userId,
                                  @Param("onlyUnread") boolean onlyUnread,
                                  @Param("offset") int offset,
                                  @Param("limit") int limit);
}
