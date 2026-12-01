package com.fugs.eat.mapper;

import com.fugs.eat.entity.ReviewReport;
import com.fugs.eat.vo.ReportItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评价举报：提交、处理与后台列表。
 */
public interface ReviewReportMapper {

    /** 提交举报。 */
    int insert(ReviewReport report);

    /** 按 id 查举报单。 */
    ReviewReport selectById(@Param("id") Long id);

    /** 待处理举报数。 */
    int countPending();

    /** 处理举报，仅待处理(0)可流转，保证幂等。 */
    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("handlerId") Long handlerId);

    /** 后台举报列表，status 为 null 查全部。 */
    List<ReportItemVO> selectPage(@Param("status") Integer status);
}
