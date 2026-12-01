package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.BottleReplyDTO;
import com.fugs.eat.dto.BottleReportDTO;
import com.fugs.eat.dto.BottleSaveDTO;
import com.fugs.eat.vo.BottleReplyVO;
import com.fugs.eat.vo.BottleReportVO;
import com.fugs.eat.vo.BottleVO;
import com.fugs.eat.vo.LoginUserVO;

import java.util.List;

/**
 * M15 干饭漂流瓶：投瓶、捞瓶、回应、举报、后台审核与过期清理。
 * 只允许本校登录用户使用；匿名只隐藏身份，不隐藏审核责任。
 */
public interface BottleService {

    /** 今日捞到的瓶子；首次访问自动捞 3 个。 */
    List<BottleVO> today(Long userId);

    /** 换一批，每天最多 5 次。 */
    List<BottleVO> refresh(Long userId);

    /** 详情；他人只能看漂流中，作者/管理员可看全部状态。 */
    BottleVO detail(Long id, Long viewerId, boolean admin);

    Long create(Long userId, BottleSaveDTO dto);

    void close(Long id, Long userId);

    /** 自动驳回后的申诉：回到待审队列。 */
    void appeal(Long id, Long userId);

    void reply(Long bottleId, Long userId, BottleReplyDTO dto);

    void report(Long userId, BottleReportDTO dto);

    List<BottleVO> mine(Long userId);

    /** 我回应过的瓶子，带回应内容与状态。 */
    List<BottleVO> replied(Long userId);

    PageResult<BottleVO> adminList(Integer status, String keyword, int pageNum, int pageSize);

    List<BottleReplyVO> pendingReplies();

    List<BottleReportVO> pendingReports();

    /** action：approve 通过 / reject 驳回 / offline 下线。 */
    void adminAudit(Long id, String action, String reason, LoginUserVO operator, String ip);

    /** action：show 展示 / hide 隐藏。 */
    void adminReply(Long id, String action);

    /** 处理举报：成立则隐藏目标，并标记举报已处理。 */
    void adminReport(Long reportId, LoginUserVO operator, String ip);

    /** 到期标记过期 + 过期 30 天清空正文，返回处理数。 */
    int expire();
}
