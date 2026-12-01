package com.fugs.eat.service;

import com.fugs.eat.dto.DishNutritionSaveDTO;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.NutritionCoverageVO;
import com.fugs.eat.vo.NutritionVO;

import java.util.List;

/**
 * M12 菜品营养：前台只读、后台维护与 CSV 批量导入。
 */
public interface DishNutritionService {

    /** 菜品营养详情；菜品不存在抛 404，未录入时返回 nutritionId=null 的占位对象。 */
    NutritionVO byDishId(Long dishId);

    /** 后台列表，status=0 只看缺失，null 查全部。 */
    List<NutritionVO> adminList(Integer status);

    /** 覆盖率：在售菜品总数 / 已录入 / 缺失 / 百分比。 */
    NutritionCoverageVO coverage();

    /** 保存单菜营养（管理员），返回最新详情。 */
    NutritionVO save(DishNutritionSaveDTO dto, LoginUserVO operator);

    /**
     * CSV 粘贴导入，每行 dishId,serving_g,calories,protein,fat,carbs,fiber,sodium。
     * 任一行非法整批回滚，返回成功写入行数。
     */
    int importCsv(String csv, LoginUserVO operator);
}
