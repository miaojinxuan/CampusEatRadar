package com.fugs.eat.service;

import com.fugs.eat.dto.NutritionProfileDTO;
import com.fugs.eat.vo.NutritionProfileVO;

/**
 * M12 用户营养档案：读取回显与保存（目标值由服务端计算）。
 */
public interface NutritionProfileService {

    /** 读取档案并计算 BMR/TDEE 回显；未设置时 exists=false。 */
    NutritionProfileVO view(Long userId);

    /** 校验身体数据、计算目标并落库，返回最新回显。 */
    NutritionProfileVO save(NutritionProfileDTO dto, Long userId);
}
