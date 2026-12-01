package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.BuddyPostSaveDTO;
import com.fugs.eat.vo.BuddyApplyVO;
import com.fugs.eat.vo.BuddyMessageVO;
import com.fugs.eat.vo.BuddyPostVO;
import com.fugs.eat.vo.LoginUserVO;

import java.util.List;

/**
 * 饭搭子：发布、列表匹配、详情、申请审批、站内信与后台审核。
 */
public interface BuddyService {

    PageResult<BuddyPostVO> list(Long tagId, Integer activityType, String keyword,
                                 int pageNum, int pageSize, LoginUserVO viewer);

    Long create(BuddyPostSaveDTO dto, LoginUserVO user);

    BuddyPostVO detail(Long id, LoginUserVO viewer);

    List<BuddyPostVO> mine(Long userId);

    List<BuddyPostVO> applied(Long userId);

    void apply(Long postId, String message, LoginUserVO user);

    void auditApply(Long postId, Long applyId, boolean approve, LoginUserVO user);

    void close(Long postId, LoginUserVO user);

    /** 作者看全部申请，其他登录用户只看自己的。 */
    List<BuddyApplyVO> applies(Long postId, LoginUserVO viewer);

    /** 仅作者与已通过成员可读取会话。 */
    List<BuddyMessageVO> messages(Long postId, LoginUserVO user);

    void sendMessage(Long postId, Long toUserId, String content, LoginUserVO user);

    PageResult<BuddyPostVO> adminList(Integer status, int pageNum, int pageSize);

    /** action：approve 通过（0→1）、reject 驳回（0→4）、offline 下线（1/2→4）。 */
    void adminAudit(Long id, String action, String reason, LoginUserVO operator, String ip);

    int closeExpired();

    int countPending();
}
