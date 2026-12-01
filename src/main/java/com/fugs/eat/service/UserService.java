package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.vo.AdminUserVO;
import com.fugs.eat.vo.UserCenterVO;

public interface UserService {

    UserCenterVO getCenter(Long userId);

    PageResult<AdminUserVO> listUsers(int pageNum, int pageSize, String keyword, String role, Integer status);

    void updateStatus(Long operatorId, Long targetId, Integer status);

    /** 审核通过商家入驻：仅待审核的 STALL 账号可操作。 */
    void approveStall(Long operatorId, Long targetId);

    /** 驳回商家入驻：仅待审核的 STALL 账号可操作，原因仅写审计日志。 */
    void rejectStall(Long operatorId, Long targetId, String reason);

    boolean isEnabled(Long userId);
}
