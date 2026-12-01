package com.fugs.eat.service;

import com.fugs.eat.entity.SysNotice;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.NoticeVO;

import java.util.List;

public interface NoticeService {

    List<NoticeVO> list();

    /** 前台首页展示：仅已发布，最多 limit 条。 */
    List<NoticeVO> published(int limit);

    SysNotice get(Integer id);

    /** id 为空新增，否则更新。 */
    void save(SysNotice notice, LoginUserVO operator, String ip);

    void updateStatus(Integer id, Integer status, LoginUserVO operator, String ip);

    void delete(Integer id, LoginUserVO operator, String ip);
}
