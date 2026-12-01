package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.ReplyDTO;
import com.fugs.eat.dto.ReviewAuditDTO;
import com.fugs.eat.dto.ReviewQueryDTO;
import com.fugs.eat.dto.ReviewSubmitDTO;
import com.fugs.eat.vo.AuditItemVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.ReviewReplyVO;
import com.fugs.eat.vo.ReviewVO;

import java.util.List;

public interface ReviewService {

    /** 提交评价，默认待审，不动 dish 分数。 */
    Long submit(ReviewSubmitDTO dto, LoginUserVO user, String ip, String userAgent);

    /** 详情页展示：只返回审核通过且未删除的评价。 */
    List<ReviewVO> listApproved(Long dishId);

    PageResult<ReviewVO> mine(Long userId, int pageNum, int pageSize);

    /** 作者软删除，删除后重算分数。 */
    void delete(Long id, LoginUserVO user);

    /** 删除后 5 秒内撤销，撤销后重算分数。 */
    void restore(Long id, LoginUserVO user);

    /** 有用投票，同一用户幂等，返回最新票数。 */
    int markUseful(Long id, LoginUserVO user);

    /** 档口/管理员回复，返回评价所属菜品 id 供跳转。 */
    Long reply(Long reviewId, ReplyDTO dto, LoginUserVO user);

    /** 后台待审评价回复。 */
    List<ReviewReplyVO> pendingReplies();

    /** 审核评价回复：pass=true 展示，否则驳回。 */
    void auditReply(Long id, boolean pass);

    /** 作者对自动驳回的评价发起申诉。 */
    void appeal(Long reviewId, String reason, LoginUserVO user);

    PageResult<AuditItemVO> auditQueue(ReviewQueryDTO query);

    /** 审核通过/驳回，通过才计分。 */
    void audit(Long reviewId, ReviewAuditDTO dto);

    /** 管理员折叠：前台不再展示，但不清分数。 */
    void adminHide(Long reviewId);

    /** 管理员删除：软删除并重算分数。 */
    void adminDelete(Long reviewId);

    /** 管理员恢复：清删除标记、恢复正常展示并重算分数。 */
    void adminRestore(Long reviewId);
}
