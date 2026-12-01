package com.fugs.eat.mapper;

import com.fugs.eat.entity.Stall;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.vo.AdminStallVO;
import com.fugs.eat.vo.StallOptionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface StallMapper {

    List<StallOptionVO> selectOptions(@Param("canteenId") Integer canteenId);

    Stall selectById(@Param("id") Long id);

    /**
     * 后台列表：按关键字/食堂/状态过滤，带出食堂名与负责人昵称。
     */
    List<AdminStallVO> selectAdminList(@Param("keyword") String keyword,
                                       @Param("canteenId") Integer canteenId,
                                       @Param("status") Integer status);

    /**
     * 同食堂同楼层重名校验，excludeId 用于编辑时排除自身。
     */
    int countSameName(@Param("canteenId") Integer canteenId,
                      @Param("floorNo") Integer floorNo,
                      @Param("name") String name,
                      @Param("excludeId") Long excludeId);

    int insert(Stall stall);

    /** 只更新基础字段，不触碰 manager_id / dish_cnt / avg_score。 */
    int update(Stall stall);

    int updateStatus(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 可绑定为负责人的 STALL 账号：未绑定或已绑定当前档口的账号。
     */
    List<SysUser> selectManagerCandidates(@Param("stallId") Long stallId);

    SysUser selectUserById(@Param("id") Long id);

    int updateManager(@Param("id") Long id, @Param("managerId") Long managerId);

    int updateUserStall(@Param("userId") Long userId, @Param("stallId") Long stallId);

    /**
     * 回填档口冗余字段：在售菜品数与均分。
     */
    int refreshAggregate(@Param("stallId") Long stallId);
}
