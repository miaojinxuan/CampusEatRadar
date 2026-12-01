package com.fugs.eat.service.impl;

import com.fugs.eat.entity.SysOperationLog;
import com.fugs.eat.mapper.SysOperationLogMapper;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.vo.LoginUserVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 后台操作审计日志服务。
 * <p>
 * 记录操作人、模块、动作、目标 id、详情与 IP，字段按库列宽截断，避免超长写库失败。
 * 本类不加独立事务，随调用方事务提交/回滚，保证日志与业务结果一致。
 * 依赖表：sys_operation_log。
 */
@Service
public class OperationLogServiceImpl implements OperationLogService {

    private static final int MODULE_MAX = 30;
    private static final int ACTION_MAX = 30;
    private static final int DETAIL_MAX = 500;
    private static final int IP_MAX = 40;
    private static final int NAME_MAX = 32;

    @Autowired
    private SysOperationLogMapper logMapper;

    /**
     * 写入一条操作日志。operator 允许为空（系统操作）；所有文本字段按列宽截断。
     * 写库失败会随调用方事务抛出，调用方需自行保证关键业务不被日志拖垮。
     */
    @Override
    public void record(String module, String action, Long targetId, String detail,
                       LoginUserVO operator, String ip) {
        SysOperationLog log = new SysOperationLog();
        log.setOperatorId(operator == null ? null : operator.getId());
        log.setOperatorName(operator == null ? null : cut(operator.getNickname(), NAME_MAX));
        log.setModule(cut(module, MODULE_MAX));
        log.setAction(cut(action, ACTION_MAX));
        log.setTargetId(targetId);
        log.setDetail(cut(detail, DETAIL_MAX));
        log.setIp(cut(ip, IP_MAX));
        logMapper.insert(log);
    }

    /** 最近 N 条日志，limit 夹在 1~50。 */
    @Override
    public List<SysOperationLog> recent(int limit) {
        return logMapper.selectRecent(Math.min(Math.max(limit, 1), 50));
    }

    /** 按字符数截断，避免超过数据库列宽。 */
    private String cut(String value, int max) {
        if (value == null || value.length() <= max) {
            return value;
        }
        return value.substring(0, max);
    }
}
