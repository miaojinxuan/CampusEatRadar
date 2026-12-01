package com.fugs.eat.service.impl;

import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.DishNutritionSaveDTO;
import com.fugs.eat.entity.Dish;
import com.fugs.eat.entity.DishNutrition;
import com.fugs.eat.mapper.DishMapper;
import com.fugs.eat.mapper.DishNutritionMapper;
import com.fugs.eat.service.DishNutritionService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.NutritionCoverageVO;
import com.fugs.eat.vo.NutritionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜品营养服务：前台只读 + 后台单菜维护 + CSV 粘贴导入。
 * <p>
 * 数据来源分级（source）：1 成分表/包装标签、2 配方拆解、3 同品类估算、4 投稿/AI 草稿；
 * confidence 1~3 表示可信度；status 0 草稿 / 1 待复核 / 2 已审核。
 * 缺数据时前台返回 nutritionId=null 的占位对象，绝不按 0 千卡展示。
 */
@Service
public class DishNutritionServiceImpl implements DishNutritionService {

    private static final String[] SOURCE_DESC = {"", "成分表/包装标签", "配方拆解", "同品类估算", "学生投稿/AI 草稿"};
    private static final String[] CONFIDENCE_DESC = {"", "低", "中", "高"};
    private static final String[] STATUS_DESC = {"草稿", "待复核", "已审核"};
    private static final int MAX_IMPORT_ROWS = 200;

    @Autowired
    private DishNutritionMapper nutritionMapper;

    @Autowired
    private DishMapper dishMapper;

    /** 菜品不存在抛 404；未录入营养时返回 hasCovered=false 的占位对象。 */
    @Override
    public NutritionVO byDishId(Long dishId) {
        if (dishId == null) {
            throw new BusinessException(ResultCode.NOT_FOUND);
        }
        NutritionVO vo = nutritionMapper.selectViewByDishId(dishId);
        if (vo == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在");
        }
        decorate(vo);
        return vo;
    }

    /** 后台列表：status=0 只看缺失，1/2 按营养状态过滤，其余值按全部处理。 */
    @Override
    public List<NutritionVO> adminList(Integer status) {
        Integer filter = (status != null && status >= 0 && status <= 2) ? status : null;
        List<NutritionVO> rows = nutritionMapper.selectAdminList(filter);
        for (NutritionVO row : rows) {
            decorate(row);
        }
        return rows;
    }

    /** 覆盖率为 0 时百分比取 0，避免除零。 */
    @Override
    public NutritionCoverageVO coverage() {
        int total = nutritionMapper.countActiveDishes();
        int covered = nutritionMapper.countCovered();
        NutritionCoverageVO vo = new NutritionCoverageVO();
        vo.setTotal(total);
        vo.setCovered(covered);
        vo.setMissing(Math.max(total - covered, 0));
        vo.setPercent(total == 0 ? 0 : Math.round(covered * 100f / total));
        return vo;
    }

    /**
     * 保存单菜营养。所有数值做上下限校验，非法直接拒绝；
     * 保存人记为当前管理员，同时作为复核人。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public NutritionVO save(DishNutritionSaveDTO dto, LoginUserVO operator) {
        if (operator == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (dto == null || dto.getDishId() == null) {
            throw new BusinessException("请选择菜品");
        }
        Dish dish = dishMapper.selectById(dto.getDishId());
        if (dish == null) {
            throw new BusinessException(ResultCode.NOT_FOUND.getCode(), "菜品不存在");
        }
        DishNutrition entity = validate(dto, 0);
        entity.setSubmittedBy(operator.getId());
        entity.setReviewedBy(operator.getId());
        nutritionMapper.upsert(entity);
        return byDishId(dto.getDishId());
    }

    /**
     * CSV 导入：每行 dishId,serving_g,calories,protein,fat,carbs,fiber,sodium，
     * 允许首行表头；最多 200 行。任一行校验失败整批回滚，并提示行号。
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public int importCsv(String csv, LoginUserVO operator) {
        if (operator == null) {
            throw new BusinessException(ResultCode.UNAUTHORIZED);
        }
        if (csv == null || csv.trim().isEmpty()) {
            throw new BusinessException("请粘贴 CSV 内容");
        }
        String[] lines = csv.split("\\r?\\n");
        List<DishNutrition> rows = new ArrayList<>();
        for (int i = 0; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] cells = line.split(",");
            if (cells.length < 8) {
                if (i == 0) {
                    continue;
                }
                throw new BusinessException("第 " + (i + 1) + " 行格式不对，需要 8 列");
            }
            Long dishId;
            try {
                dishId = Long.valueOf(cells[0].trim());
            } catch (NumberFormatException e) {
                // 首行表头直接跳过
                if (i == 0) {
                    continue;
                }
                throw new BusinessException("第 " + (i + 1) + " 行菜品 ID 不是数字");
            }
            DishNutritionSaveDTO dto = new DishNutritionSaveDTO();
            dto.setDishId(dishId);
            try {
                dto.setServingG(Integer.valueOf(cells[1].trim()));
                dto.setCaloriesKcal(Integer.valueOf(cells[2].trim()));
                dto.setProteinG(new BigDecimal(cells[3].trim()));
                dto.setFatG(new BigDecimal(cells[4].trim()));
                dto.setCarbsG(new BigDecimal(cells[5].trim()));
                dto.setFiberG(cells[6].trim().isEmpty() ? null : new BigDecimal(cells[6].trim()));
                dto.setSodiumMg(cells[7].trim().isEmpty() ? null : Integer.valueOf(cells[7].trim()));
            } catch (NumberFormatException e) {
                throw new BusinessException("第 " + (i + 1) + " 行存在非数字字段");
            }
            if (nutritionMapper.selectEntityByDishId(dishId) != null) {
                // 已存在视为更新，保留原来源，避免批量导入覆盖人工标注
                DishNutrition existing = nutritionMapper.selectEntityByDishId(dishId);
                dto.setSource(existing.getSource());
                dto.setConfidence(existing.getConfidence());
                dto.setStatus(existing.getStatus());
            } else {
                dto.setSource(3);
                dto.setConfidence(2);
                dto.setStatus(2);
            }
            if (dishMapper.selectById(dishId) == null) {
                throw new BusinessException("第 " + (i + 1) + " 行菜品不存在：" + dishId);
            }
            DishNutrition entity = validate(dto, i + 1);
            entity.setSubmittedBy(operator.getId());
            entity.setReviewedBy(operator.getId());
            rows.add(entity);
            if (rows.size() > MAX_IMPORT_ROWS) {
                throw new BusinessException("单次最多导入 " + MAX_IMPORT_ROWS + " 行");
            }
        }
        if (rows.isEmpty()) {
            throw new BusinessException("没有可导入的数据行");
        }
        for (DishNutrition entity : rows) {
            nutritionMapper.upsert(entity);
        }
        return rows.size();
    }

    /** 校验并转换为实体；lineNo>0 时错误信息带行号。 */
    private DishNutrition validate(DishNutritionSaveDTO dto, int lineNo) {
        String prefix = lineNo > 0 ? "第 " + lineNo + " 行：" : "";
        int serving = dto.getServingG() == null ? 0 : dto.getServingG();
        if (serving < 50 || serving > 2000) {
            throw new BusinessException(prefix + "份量需在 50 ~ 2000 克之间");
        }
        int calories = dto.getCaloriesKcal() == null ? -1 : dto.getCaloriesKcal();
        if (calories < 0 || calories > 3000) {
            throw new BusinessException(prefix + "热量需在 0 ~ 3000 千卡之间");
        }
        BigDecimal protein = nonNegative(dto.getProteinG(), 300, prefix + "蛋白质");
        BigDecimal fat = nonNegative(dto.getFatG(), 300, prefix + "脂肪");
        BigDecimal carbs = nonNegative(dto.getCarbsG(), 400, prefix + "碳水");
        BigDecimal fiber = null;
        if (dto.getFiberG() != null) {
            fiber = nonNegative(dto.getFiberG(), 100, prefix + "膳食纤维");
        }
        Integer sodium = dto.getSodiumMg();
        if (sodium != null && (sodium < 0 || sodium > 10000)) {
            throw new BusinessException(prefix + "钠需在 0 ~ 10000 毫克之间");
        }
        int source = dto.getSource() == null ? 3 : dto.getSource();
        if (source < 1 || source > 4) {
            throw new BusinessException(prefix + "数据来源不合法");
        }
        int confidence = dto.getConfidence() == null ? 2 : dto.getConfidence();
        if (confidence < 1 || confidence > 3) {
            throw new BusinessException(prefix + "可信度需在 1 ~ 3 之间");
        }
        int status = dto.getStatus() == null ? 2 : dto.getStatus();
        if (status < 0 || status > 2) {
            throw new BusinessException(prefix + "状态不合法");
        }

        DishNutrition entity = new DishNutrition();
        entity.setDishId(dto.getDishId());
        entity.setServingG(serving);
        entity.setCaloriesKcal(calories);
        entity.setProteinG(protein);
        entity.setFatG(fat);
        entity.setCarbsG(carbs);
        entity.setFiberG(fiber);
        entity.setSodiumMg(sodium);
        entity.setSource(source);
        entity.setConfidence(confidence);
        entity.setStatus(status);
        return entity;
    }

    private BigDecimal nonNegative(BigDecimal value, int max, String label) {
        BigDecimal actual = value == null ? BigDecimal.ZERO : value;
        if (actual.compareTo(BigDecimal.ZERO) < 0 || actual.compareTo(new BigDecimal(max)) > 0) {
            throw new BusinessException(label + "需在 0 ~ " + max + " 克之间");
        }
        return actual;
    }

    /** 补齐来源/可信度/状态的中文文案，空对象（未录入）不填。 */
    private void decorate(NutritionVO vo) {
        if (vo == null || !vo.isCovered()) {
            return;
        }
        vo.setSourceDesc(desc(SOURCE_DESC, vo.getSource()));
        vo.setConfidenceDesc(desc(CONFIDENCE_DESC, vo.getConfidence()));
        vo.setStatusDesc(desc(STATUS_DESC, vo.getStatus()));
    }

    private String desc(String[] values, Integer code) {
        if (code == null || code < 0 || code >= values.length) {
            return "";
        }
        return values[code];
    }
}
