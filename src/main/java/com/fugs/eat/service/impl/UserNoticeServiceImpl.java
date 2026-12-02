package com.fugs.eat.service.impl;

import com.fugs.eat.entity.UserNotice;
import com.fugs.eat.mapper.UserNoticeMapper;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.vo.UserNoticeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户站内信服务。
 * <p>
 * 写入使用 REQUIRES_NEW 独立事务：作为审核/举报/投稿等主业务的旁路通知，
 * 通知失败不回滚主事务。类型：1 审核 / 2 回复 / 3 举报 / 5 投稿，其余归为 4 系统。
 * 依赖表：user_notice。
 */
@Service
public class UserNoticeServiceImpl implements UserNoticeService {

    private static final int TITLE_MAX = 80;
    private static final int CONTENT_MAX = 500;

    @Autowired
    private UserNoticeMapper noticeMapper;

    /**
     * 发送一条站内信。userId/title 为空直接忽略；非法 type 归为 4（系统）；
     * 标题、内容按库字段长度截断；refId 关联业务对象（如投稿/评价 id）。
     */
    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW, rollbackFor = Exception.class)
    public void send(Long userId, int type, String title, String content, Long refId) {
        if (userId == null || title == null) {
            return;
        }
        UserNotice notice = new UserNotice();
        notice.setUserId(userId);
        notice.setType(type < 1 || type > 5 ? 4 : type);
        notice.setTitle(cut(title, TITLE_MAX));
        notice.setContent(cut(content, CONTENT_MAX));
        notice.setRefId(refId);
        noticeMapper.insert(notice);
    }

    /** 未读数。 */
    @Override
    public int unread(Long userId) {
        return noticeMapper.countUnread(userId);
    }

    /** 标记单条已读（id 为空则不操作），返回最新未读数。 */
    @Override
    public int markRead(Long userId, Long id) {
        if (id != null) {
            noticeMapper.markRead(id, userId);
        }
        return noticeMapper.countUnread(userId);
    }

    /** 全部标记已读，未读数必然为 0，故直接返回 0。 */
    @Override
    public int markAllRead(Long userId) {
        noticeMapper.markAllRead(userId);
        return 0;
    }

    /** 最近 N 条，limit 夹在 1~50。 */
    @Override
    public List<UserNoticeVO> latest(Long userId, int limit) {
        List<UserNoticeVO> rows = noticeMapper.selectLatest(userId, clamp(limit));
        decorate(rows);
        return rows;
    }

    /** 增量拉取 seq > afterSeq 的通知，用于轮询/长连接补拉；afterSeq 负数按 0 处理。 */
    @Override
    public List<UserNoticeVO> pull(Long userId, long afterSeq, int limit) {
        List<UserNoticeVO> rows = noticeMapper.selectAfter(userId, Math.max(afterSeq, 0), clamp(limit));
        decorate(rows);
        return rows;
    }

    @Override
    public List<UserNoticeVO> page(Long userId, boolean onlyUnread, int offset, int limit) {
        List<UserNoticeVO> rows = noticeMapper.selectPage(userId, onlyUnread,
                Math.max(offset, 0), clamp(limit));
        decorate(rows);
        return rows;
    }

    @Override
    public int count(Long userId, boolean onlyUnread) {
        return noticeMapper.countPage(userId, onlyUnread);
    }

    private void decorate(List<UserNoticeVO> rows) {
        for (UserNoticeVO row : rows) {
            row.setTypeDesc(typeDesc(row.getType()));
        }
    }

    /** 类型 4（系统）以及未列出的值统一展示为“系统”。 */
    private String typeDesc(Integer type) {
        if (type == null) {
            return "系统";
        }
        switch (type) {
            case 1:
                return "审核";
            case 2:
                return "回复";
            case 3:
                return "举报";
            case 5:
                return "投稿";
            default:
                return "系统";
        }
    }

    private int clamp(int limit) {
        return Math.min(Math.max(limit, 1), 50);
    }

    private String cut(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
