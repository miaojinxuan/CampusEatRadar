package com.fugs.eat.mapper;

import com.fugs.eat.entity.SysOperationLog;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SysOperationLogMapper {

    int insert(SysOperationLog log);

    List<SysOperationLog> selectRecent(@Param("limit") int limit);
}
