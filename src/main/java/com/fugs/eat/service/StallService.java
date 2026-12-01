package com.fugs.eat.service;

import com.fugs.eat.entity.Canteen;
import com.fugs.eat.entity.Stall;
import com.fugs.eat.entity.SysUser;
import com.fugs.eat.vo.AdminStallVO;
import com.fugs.eat.vo.LoginUserVO;

import java.util.List;

/**
 * 后台档口管理：维护档口主数据、启停与负责人绑定。
 */
public interface StallService {

    /** 后台列表，status 为空表示全部。 */
    List<AdminStallVO> list(String keyword, Integer canteenId, Integer status);

    Stall get(Long id);

    /** 新增或更新档口，返回主键。 */
    Long save(Stall form, LoginUserVO operator, String ip);

    /** 启停档口：0 停用、1 启用。 */
    void updateStatus(Long id, Integer status, LoginUserVO operator, String ip);

    /** 绑定负责人；managerId 为空表示解绑。 */
    void bindManager(Long id, Long managerId, LoginUserVO operator, String ip);

    /** 可绑定为负责人的 STALL 账号。 */
    List<SysUser> managerCandidates(Long stallId);

    /** 启用中的食堂，供表单下拉。 */
    List<Canteen> canteens();

    /** 固定档口分类，前端下拉与服务端校验共用。 */
    List<String> categories();
}
