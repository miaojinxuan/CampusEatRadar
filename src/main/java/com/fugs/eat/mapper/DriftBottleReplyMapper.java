package com.fugs.eat.mapper;

import com.fugs.eat.entity.DriftBottleReply;
import com.fugs.eat.vo.BottleReplyVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 漂流瓶回应：先发后审，一瓶一人一条。
 */
public interface DriftBottleReplyMapper {

    int insert(DriftBottleReply reply);

    DriftBottleReply selectById(@Param("id") Long id);

    DriftBottleReply selectByBottleAndUser(@Param("bottleId") Long bottleId,
                                           @Param("userId") Long userId);

    /** includePending=true 时作者/管理员可见待审回应。 */
    List<BottleReplyVO> selectByBottle(@Param("bottleId") Long bottleId,
                                       @Param("includePending") boolean includePending);

    List<BottleReplyVO> selectPending();

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    int incrementReportCnt(@Param("id") Long id);

    int updateRisk(@Param("id") Long id,
                   @Param("riskScore") Integer riskScore,
                   @Param("source") Integer source);

    /** 作者申诉：已隐藏 → 待审。 */
    int appealToPending(@Param("id") Long id, @Param("userId") Long userId);

    int countByStatus(@Param("status") Integer status);
}
