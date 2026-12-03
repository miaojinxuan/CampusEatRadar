package com.fugs.eat.mapper;

import com.fugs.eat.entity.SysOperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 后台操作日志表数据访问：写入与最近记录查询。
 */
public interface SysOperationLogMapper {

    int insert(SysOperationLog log);

    List<SysOperationLog> selectRecent(@Param("limit") int limit);
}
