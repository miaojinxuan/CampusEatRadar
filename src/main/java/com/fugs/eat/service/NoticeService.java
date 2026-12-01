package com.fugs.eat.service;

import com.fugs.eat.entity.SysNotice;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.NoticeVO;

import java.util.List;

public interface NoticeService {

    List<NoticeVO> list();

    /** 前台首页展示：仅已发布，最多 limit 条。 */
    List<NoticeVO> published(int limit);

    /** 前台公告详情：仅已发布，未发布/不存在抛 404 业务异常。 */
    NoticeVO publishedDetail(Integer id);

    SysNotice get(Integer id);

    /** id 为空新增，否则更新。 */
    void save(SysNotice notice, LoginUserVO operator, String ip);

    void updateStatus(Integer id, Integer status, LoginUserVO operator, String ip);

    void delete(Integer id, LoginUserVO operator, String ip);
}
