package com.fugs.eat.mapper;

import com.fugs.eat.entity.ReviewAppeal;
import com.fugs.eat.vo.AppealItemVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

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
