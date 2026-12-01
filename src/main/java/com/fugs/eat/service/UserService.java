package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.vo.AdminUserVO;
import com.fugs.eat.vo.UserCenterVO;

public interface UserService {

    UserCenterVO getCenter(Long userId);

    PageResult<AdminUserVO> listUsers(int pageNum, int pageSize, String keyword, String role, Integer status);

    void updateStatus(Long operatorId, Long targetId, Integer status);

    boolean isEnabled(Long userId);
}
