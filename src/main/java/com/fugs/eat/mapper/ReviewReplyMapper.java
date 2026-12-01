package com.fugs.eat.mapper;

import com.fugs.eat.entity.ReviewReply;
import com.fugs.eat.vo.ReviewReplyVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ReviewReplyMapper {

    int insert(ReviewReply reply);

    /** 一次查出多条评价的回复，避免 N+1；只返回已通过回复。 */
    List<ReviewReplyVO> selectByReviewIds(@Param("ids") List<Long> ids);

    /** 后台待审评价回复。 */
    List<ReviewReplyVO> selectPending();

    ReviewReply selectById(@Param("id") Long id);

    int updateAuditStatus(@Param("id") Long id, @Param("status") Integer status);
}
