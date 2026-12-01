package com.fugs.eat.service;

import com.fugs.eat.entity.SysOperationLog;
import com.fugs.eat.vo.LoginUserVO;

import java.util.List;

public interface OperationLogService {

    void record(String module, String action, Long targetId, String detail, LoginUserVO operator, String ip);

    List<SysOperationLog> recent(int limit);
}
