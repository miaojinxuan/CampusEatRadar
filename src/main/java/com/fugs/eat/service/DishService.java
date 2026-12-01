package com.fugs.eat.service;

import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.dto.DishSaveDTO;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.DishDetailVO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.StallOptionVO;

import java.util.List;

public interface DishService {

    PageResult<DishCardVO> list(DishQueryDTO query);

    /** 导出复用列表查询口径，最多 5000 行。 */
    List<DishCardVO> listForExport(DishQueryDTO query);

    /** 前台详情：下架菜品视为不存在 */
    DishDetailVO detail(Long id);

    /** 相似菜品：共享标签优先，其次同档口，最多 limit 条。 */
    List<DishCardVO> similar(Long dishId, int limit);

    /** 后台编辑回显：STALL 只能看自己档口的菜 */
    DishDetailVO detailForEdit(Long id, LoginUserVO operator);

    List<Canteen> listCanteens();

    List<StallOptionVO> listStalls(Integer canteenId);

    /** 新增返回 id，编辑返回原 id */
    Long save(DishSaveDTO dto, LoginUserVO operator);

    void updateStatus(Long id, Integer status, LoginUserVO operator);
}
