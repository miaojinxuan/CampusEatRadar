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
}
