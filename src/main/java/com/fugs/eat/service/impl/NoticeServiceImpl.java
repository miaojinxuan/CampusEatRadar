package com.fugs.eat.service.impl;

import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.entity.SysNotice;
import com.fugs.eat.mapper.SysNoticeMapper;
import com.fugs.eat.service.NoticeService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.NoticeVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

/**
 * 系统公告服务（后台维护 + 前台展示）。
 * <p>
 * 类型：1 公告 / 2 新档口 / 3 今日特价；状态：0 已下线 / 1 已发布。
 * 删除为软删除；新增/编辑/上下线/删除均写操作日志。
 * 依赖表：sys_notice、sys_operation_log。
 */
@Service
public class NoticeServiceImpl implements NoticeService {

    /** 下标对应 type-1；超出范围按“公告”兜底。 */
    private static final String[] TYPE_DESC = {"公告", "新档口", "今日特价"};

    @Autowired
    private SysNoticeMapper noticeMapper;

    @Autowired
    private OperationLogService operationLogService;

    /** 全量公告（含已下线），补中文描述。 */
    @Override
    public List<NoticeVO> list() {
        List<NoticeVO> rows = noticeMapper.selectAll();
        for (NoticeVO row : rows) {
            int type = row.getType() == null ? 1 : row.getType();
            row.setTypeDesc(type >= 1 && type <= 3 ? TYPE_DESC[type - 1] : "公告");
            row.setStatusDesc(row.getStatus() != null && row.getStatus() == 1 ? "已发布" : "已下线");
        }
        return rows;
    }

    /** 前台只取已发布(1)的公告，最多 limit 条。 */
    @Override
    public List<NoticeVO> published(int limit) {
        List<NoticeVO> result = new ArrayList<>();
        for (NoticeVO row : list()) {
            if (row.getStatus() != null && row.getStatus() == 1) {
                result.add(row);
                if (result.size() >= limit) {
                    break;
                }
            }
        }
        return result;
    }

    @Override
    public NoticeVO publishedDetail(Integer id) {
        NoticeVO notice = id == null ? null : noticeMapper.selectPublishedById(id);
        if (notice == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "公告不存在或已下线");
        }
        int type = notice.getType() == null ? 1 : notice.getType();
        notice.setTypeDesc(type >= 1 && type <= 3 ? TYPE_DESC[type - 1] : "公告");
        return notice;
    }

    @Override
    public SysNotice get(Integer id) {
        SysNotice notice = id == null ? null : noticeMapper.selectById(id);
        if (notice == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "公告不存在");
        }
        return notice;
    }

    /**
     * 新增或编辑公告：id 为空走新增，否则更新；均校验后写操作日志。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void save(SysNotice notice, LoginUserVO operator, String ip) {
        validate(notice);
        if (notice.getId() == null) {
            noticeMapper.insert(notice);
            operationLogService.record("notice", "create", notice.getId().longValue(),
                    "新增公告：" + notice.getTitle(), operator, ip);
            return;
        }
        SysNotice existing = noticeMapper.selectById(notice.getId());
        if (existing == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "公告不存在");
        }
        if (noticeMapper.update(notice) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "公告不存在");
        }
        operationLogService.record("notice", "update", notice.getId().longValue(),
                "编辑公告：" + notice.getTitle(), operator, ip);
    }

    /** 发布/下线公告；status 仅允许 0 或 1，操作写日志。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Integer id, Integer status, LoginUserVO operator, String ip) {
        if (status == null || (status != 0 && status != 1)) {
            throw new BusinessException("公告状态不合法");
        }
        if (noticeMapper.updateStatus(id, status) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "公告不存在");
        }
        operationLogService.record("notice", status == 1 ? "publish" : "offline", id.longValue(),
                "公告#" + id + " " + (status == 1 ? "发布" : "下线"), operator, ip);
    }

    /** 软删除公告（置删除标记，不物理删除），操作写日志。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Integer id, LoginUserVO operator, String ip) {
        if (noticeMapper.softDelete(id) == 0) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "公告不存在");
        }
        operationLogService.record("notice", "delete", id.longValue(),
                "删除公告#" + id, operator, ip);
    }

    /** 校验并回填默认值：标题 2~80、内容 1~500、类型默认 1、状态默认 1。 */
    private void validate(SysNotice notice) {
        if (notice == null) {
            throw new BusinessException("公告内容不能为空");
        }
        String title = notice.getTitle() == null ? "" : notice.getTitle().trim();
        String content = notice.getContent() == null ? "" : notice.getContent().trim();
        if (title.length() < 2 || title.length() > 80) {
            throw new BusinessException("标题需为 2-80 个字符");
        }
        if (content.isEmpty() || content.length() > 500) {
            throw new BusinessException("内容需为 1-500 个字符");
        }
        int type = notice.getType() == null ? 1 : notice.getType();
        if (type < 1 || type > 3) {
            throw new BusinessException("公告类型不合法");
        }
        int status = notice.getStatus() == null ? 1 : notice.getStatus();
        if (status != 0 && status != 1) {
            throw new BusinessException("公告状态不合法");
        }
        notice.setTitle(title);
        notice.setContent(content);
        notice.setType(type);
        notice.setStatus(status);
    }
}
