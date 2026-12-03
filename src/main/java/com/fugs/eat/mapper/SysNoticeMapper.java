package com.fugs.eat.mapper;

import com.fugs.eat.entity.SysNotice;
import com.fugs.eat.vo.NoticeVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统公告表数据访问：前台展示与后台分页。
 */
public interface SysNoticeMapper {

    List<NoticeVO> selectAll();

    NoticeVO selectPublishedById(@Param("id") Integer id);

    SysNotice selectById(@Param("id") Integer id);

    int insert(SysNotice notice);

    int update(SysNotice notice);

    int updateStatus(@Param("id") Integer id, @Param("status") Integer status);

    int softDelete(@Param("id") Integer id);
}
