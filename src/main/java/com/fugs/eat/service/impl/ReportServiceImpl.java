package com.fugs.eat.service.impl;

import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.entity.Review;
import com.fugs.eat.entity.ReviewAppeal;
import com.fugs.eat.entity.ReviewReport;
import com.fugs.eat.mapper.ReviewAppealMapper;
import com.fugs.eat.mapper.ReviewMapper;
import com.fugs.eat.mapper.ReviewReportMapper;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.service.ReportService;
import com.fugs.eat.service.ReviewService;
import com.fugs.eat.service.UserNoticeService;
import com.fugs.eat.vo.AppealItemVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.ReportItemVO;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 评价举报与申诉的后台处理服务。
 * <p>
 * 举报状态：0 待处理 / 1 已折叠 / 2 已删除 / 3 已驳回；
 * 申诉状态：0 待处理 / 1 已通过 / 2 已驳回。
 * 处理时通过 {@link ReviewService} 折叠/删除/恢复评价，并在同一事务内写操作日志；
 * 站内信为旁路，异常只记录日志、不阻断主流程。
 * 依赖表：review_report、review_appeal、review。
 */
@Service
public class ReportServiceImpl implements ReportService {

    private static final Logger log = LoggerFactory.getLogger(ReportServiceImpl.class);

    @Autowired
    private ReviewReportMapper reportMapper;

    @Autowired
    private ReviewAppealMapper appealMapper;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private UserNoticeService userNoticeService;

    @Autowired
    private OperationLogService operationLogService;

    /** 举报分页列表，补齐原因与状态中文描述。 */
    @Override
    public PageResult<ReportItemVO> reports(Integer status, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 20);

        PageHelper.startPage(safePageNum, safePageSize);
        List<ReportItemVO> rows = reportMapper.selectPage(status);
        PageInfo<ReportItemVO> pageInfo = new PageInfo<>(rows);
        for (ReportItemVO row : rows) {
            row.setReasonTypeDesc(reasonDesc(row.getReasonType()));
            row.setStatusDesc(reportStatusDesc(row.getStatus()));
        }
        return PageResult.of(pageInfo.getTotal(), safePageNum, safePageSize, rows);
    }

    /** 申诉分页列表，补齐状态中文描述。 */
    @Override
    public PageResult<AppealItemVO> appeals(Integer status, int pageNum, int pageSize) {
        int safePageNum = Math.max(pageNum, 1);
        int safePageSize = Math.min(Math.max(pageSize, 1), 20);

        PageHelper.startPage(safePageNum, safePageSize);
        List<AppealItemVO> rows = appealMapper.selectPage(status);
        PageInfo<AppealItemVO> pageInfo = new PageInfo<>(rows);
        for (AppealItemVO row : rows) {
            row.setStatusDesc(appealStatusDesc(row.getStatus()));
        }
        return PageResult.of(pageInfo.getTotal(), safePageNum, safePageSize, rows);
    }

    /**
     * 处理举报。action：fold 折叠（→1）、delete 删除（→2）、reject 驳回（→3）。
     * 仅允许处理待处理(0)的举报；先调用评价服务执行折叠/删除副作用，再条件更新举报状态，
     * 更新 0 行说明已被并发处理。副作用：改评价状态、写操作日志、通知评价作者。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleReport(Long id, String action, LoginUserVO operator, String ip) {
        ReviewReport report = requireReport(id);
        if (report.getStatus() == null || report.getStatus() != 0) {
            throw new BusinessException("该举报已处理");
        }

        int targetStatus;
        if ("fold".equals(action)) {
            reviewService.adminHide(report.getReviewId());
            targetStatus = 1;
        } else if ("delete".equals(action)) {
            reviewService.adminDelete(report.getReviewId());
            targetStatus = 2;
        } else if ("reject".equals(action)) {
            targetStatus = 3;
        } else {
            throw new BusinessException("处理动作不合法");
        }

        // 条件更新，防止同一举报被重复处理
        if (reportMapper.updateStatus(id, targetStatus, operatorId(operator)) == 0) {
            throw new BusinessException("该举报已处理");
        }
        operationLogService.record("report", action, id,
                "举报#" + id + " 评价#" + report.getReviewId() + " -> " + reportStatusDesc(targetStatus),
                operator, ip);
        notifyReviewAuthor(report.getReviewId(), targetStatus);
    }

    /**
     * 处理申诉。action：approve 通过并恢复评价（→1）、reject 驳回（→2）。
     * 仅允许处理待处理(0)的申诉；副作用：改评价状态、写操作日志、通知申诉人。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void handleAppeal(Long id, String action, LoginUserVO operator, String ip) {
        ReviewAppeal appeal = appealMapper.selectById(id);
        if (appeal == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "申诉不存在");
        }
        if (appeal.getStatus() == null || appeal.getStatus() != 0) {
            throw new BusinessException("该申诉已处理");
        }

        int targetStatus;
        if ("approve".equals(action)) {
            reviewService.adminRestore(appeal.getReviewId());
            targetStatus = 1;
        } else if ("reject".equals(action)) {
            targetStatus = 2;
        } else {
            throw new BusinessException("处理动作不合法");
        }

        // 条件更新，防止同一申诉被重复处理
        if (appealMapper.updateStatus(id, targetStatus, operatorId(operator)) == 0) {
            throw new BusinessException("该申诉已处理");
        }
        operationLogService.record("appeal", action, id,
                "申诉#" + id + " 评价#" + appeal.getReviewId() + " -> " + appealStatusDesc(targetStatus),
                operator, ip);
        notifyAppealUser(appeal.getUserId(), targetStatus);
    }

    /**
     * 通知评价作者：仅折叠/删除时发送；发送失败被吞掉，保证举报处理结果已提交。
     */
    private void notifyReviewAuthor(Long reviewId, int reportStatus) {
        if (reportStatus != 1 && reportStatus != 2) {
            return;
        }
        try {
            Review review = reviewMapper.selectById(reviewId);
            if (review == null) {
                return;
            }
            String title = reportStatus == 1 ? "评价被折叠" : "评价已删除";
            String content = reportStatus == 1
                    ? "你的评价因举报被折叠，详情页将不再展示。"
                    : "你的评价因举报被删除，相关评分已重算。";
            userNoticeService.send(review.getUserId(), 3, title, content, reviewId);
        } catch (Exception e) {
            log.warn("举报站内信写入失败 reviewId={}", reviewId, e);
        }
    }

    /** 通知申诉人处理结果；通知失败仅记日志，不影响申诉状态。 */
    private void notifyAppealUser(Long userId, int appealStatus) {
        try {
            String title = appealStatus == 1 ? "申诉已通过" : "申诉未通过";
            String content = appealStatus == 1
                    ? "你的申诉已通过，评价已恢复展示。"
                    : "你的申诉未通过，如有疑问请联系管理员。";
            userNoticeService.send(userId, 3, title, content, null);
        } catch (Exception e) {
            log.warn("申诉站内信写入失败 userId={}", userId, e);
        }
    }

    private ReviewReport requireReport(Long id) {
        ReviewReport report = id == null ? null : reportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "举报不存在");
        }
        return report;
    }

    private Long operatorId(LoginUserVO operator) {
        return operator == null ? null : operator.getId();
    }

    private String reasonDesc(Integer type) {
        if (type == null) {
            return "其他";
        }
        switch (type) {
            case 1:
                return "垃圾广告";
            case 2:
                return "人身攻击";
            case 3:
                return "虚假信息";
            default:
                return "其他";
        }
    }

    private String reportStatusDesc(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 0:
                return "待处理";
            case 1:
                return "已折叠";
            case 2:
                return "已删除";
            case 3:
                return "已驳回";
            default:
                return "";
        }
    }

    private String appealStatusDesc(Integer status) {
        if (status == null) {
            return "";
        }
        switch (status) {
            case 0:
                return "待处理";
            case 1:
                return "已通过";
            case 2:
                return "已驳回";
            default:
                return "";
        }
    }
}
