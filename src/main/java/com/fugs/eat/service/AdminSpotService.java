package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.SpotVO;

/**
 * 后台宝藏审核服务接口：通过 / 驳回 / 下线 / 合并。
 */
public interface AdminSpotService {

    PageResult<SpotVO> list(Integer status, int pageNum, int pageSize);

    void handle(Long id, String action, String rejectReason, LoginUserVO operator, String ip);

    void merge(Long id, Long targetId, LoginUserVO operator, String ip);
}
