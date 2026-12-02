package com.fugs.eat.service;

import com.fugs.eat.vo.UserNoticeVO;

import java.util.List;

public interface UserNoticeService {

    /** 站内信写入：独立事务，失败不影响主业务。 */
    void send(Long userId, int type, String title, String content, Long refId);

    int unread(Long userId);

    int markRead(Long userId, Long id);

    int markAllRead(Long userId);

    List<UserNoticeVO> latest(Long userId, int limit);

    List<UserNoticeVO> pull(Long userId, long afterSeq, int limit);

    /** 通知中心分页（offset/limit），onlyUnread 只取未读。 */
    List<UserNoticeVO> page(Long userId, boolean onlyUnread, int offset, int limit);

    /** 通知中心总数，与 page 使用相同的过滤条件。 */
    int count(Long userId, boolean onlyUnread);
}
