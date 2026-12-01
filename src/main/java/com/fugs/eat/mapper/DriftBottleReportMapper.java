package com.fugs.eat.mapper;

import com.fugs.eat.entity.DriftBottleReport;
import com.fugs.eat.vo.BottleReportVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 漂流瓶举报：唯一键保证同一用户对同一对象只举报一次。
 */
public interface DriftBottleReportMapper {

    int insert(DriftBottleReport report);

    DriftBottleReport selectById(@Param("id") Long id);

    List<BottleReportVO> selectPending();

    int markHandled(@Param("id") Long id);

    int countPending();
}
