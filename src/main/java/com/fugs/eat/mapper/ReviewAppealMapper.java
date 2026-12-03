package com.fugs.eat.mapper;

import com.fugs.eat.entity.ReviewAppeal;
import com.fugs.eat.vo.AppealItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 评价申诉表数据访问：创建、分页与状态流转。
 */
public interface ReviewAppealMapper {

    int insert(ReviewAppeal appeal);

    ReviewAppeal selectById(@Param("id") Long id);

    int countPending();

    int countPendingByReview(@Param("reviewId") Long reviewId);

    int updateStatus(@Param("id") Long id,
                     @Param("status") Integer status,
                     @Param("handlerId") Long handlerId);

    List<AppealItemVO> selectPage(@Param("status") Integer status);
}
