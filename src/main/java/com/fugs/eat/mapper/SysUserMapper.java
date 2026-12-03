package com.fugs.eat.mapper;

import com.fugs.eat.entity.SysUser;
import org.apache.ibatis.annotations.Param;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 用户表数据访问：登录、失败计数、信用分与食堂归属。
 */
public interface SysUserMapper {

    SysUser selectByUsername(@Param("username") String username);

    SysUser selectById(@Param("id") Long id);

    Integer selectStatusById(@Param("id") Long id);

    int insert(SysUser user);

    int updateLoginFail(@Param("id") Long id,
                        @Param("failCnt") int failCnt,
                        @Param("lockUntil") LocalDateTime lockUntil);

    int updateLoginSuccess(@Param("id") Long id, @Param("ip") String ip);

    int updateStatus(@Param("id") Long id, @Param("status") int status);

    int updatePassword(@Param("id") Long id, @Param("password") String password);

    List<SysUser> selectPage(@Param("keyword") String keyword,
                             @Param("role") String role,
                             @Param("status") Integer status);
}
