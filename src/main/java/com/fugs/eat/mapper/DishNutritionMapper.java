package com.fugs.eat.mapper;

import com.fugs.eat.entity.DishNutrition;
import com.fugs.eat.vo.NutritionVO;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * M12 菜品营养：一菜一条的读取、后台列表与覆盖率统计。
 */
public interface DishNutritionMapper {

    /** 记餐计算用：按菜品取营养实体，无记录返回 null。 */
    DishNutrition selectEntityByDishId(@Param("dishId") Long dishId);

    /** 详情/编辑回显：菜单条查询，未录入时 nutritionId 为 null。 */
    NutritionVO selectViewByDishId(@Param("dishId") Long dishId);

    /**
     * 后台列表：以 dish 为主表左连营养，缺失项排在最前。
     *
     * @param status null 查全部；0 只看缺失；1/2 按营养状态过滤
     */
    List<NutritionVO> selectAdminList(@Param("status") Integer status);

    /** 新增或按 dish_id 更新营养。 */
    int upsert(DishNutrition nutrition);

    /** 在售菜品总数（deleted=0 且 status≠0）。 */
    int countActiveDishes();

    /** 已有营养记录的在售菜品数。 */
    int countCovered();
}
