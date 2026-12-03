package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.dto.DishNutritionSaveDTO;
import com.fugs.eat.service.DashboardService;
import com.fugs.eat.service.DishNutritionService;
import com.fugs.eat.vo.LoginUserVO;
import com.fugs.eat.vo.NutritionVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;

/**
 * 后台营养管理（管理员），前缀 /admin/nutrition。
 * <p>
 * 页面统一骨架：覆盖率 KPI + 左编辑表单 + 右菜品营养列表 + CSV 导入；
 * 只展示菜品营养，不展示任何学生的记餐明细。
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminNutritionController {

    @Autowired
    private DishNutritionService dishNutritionService;

    @Autowired
    private DashboardService dashboardService;

    /** status：null 全部、0 缺失、1 待复核、2 已审核；editDishId 回填左侧表单。 */
    @GetMapping("/nutrition")
    public String list(@RequestParam(required = false) Integer status,
                       @RequestParam(required = false) Long editDishId,
                       HttpSession session,
                       Model model) {
        model.addAttribute("status", status);
        model.addAttribute("rows", dishNutritionService.adminList(status));
        model.addAttribute("coverage", dishNutritionService.coverage());
        model.addAttribute("dashboard", dashboardService.kpi());
        model.addAttribute("form", buildForm(editDishId));
        return "admin/nutrition";
    }

    /** 单菜保存；dishId 以路径为准，避免表单被篡改。 */
    @PostMapping("/nutrition/{dishId}/save")
    public String save(@PathVariable Long dishId,
                       DishNutritionSaveDTO dto,
                       HttpSession session,
                       RedirectAttributes redirect) {
        dto.setDishId(dishId);
        try {
            dishNutritionService.save(dto, current(session));
            redirect.addFlashAttribute("message", "营养数据已保存");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/nutrition?editDishId=" + dishId;
    }

    /** CSV 粘贴导入，任一行失败整批回滚，错误带行号。 */
    @PostMapping("/nutrition/import")
    public String importCsv(@RequestParam(required = false) String csv,
                            HttpSession session,
                            RedirectAttributes redirect) {
        try {
            int rows = dishNutritionService.importCsv(csv, current(session));
            redirect.addFlashAttribute("message", "已导入 " + rows + " 行营养数据");
        } catch (BusinessException e) {
            redirect.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/nutrition";
    }

    /** 编辑态优先取已录入值；未录入时给一份带 dishId 的空表单。 */
    private DishNutritionSaveDTO buildForm(Long editDishId) {
        DishNutritionSaveDTO form = new DishNutritionSaveDTO();
        form.setSource(3);
        form.setConfidence(2);
        form.setStatus(2);
        if (editDishId == null) {
            return form;
        }
        NutritionVO vo = dishNutritionService.byDishId(editDishId);
        form.setDishId(vo.getDishId());
        form.setServingG(vo.getServingG());
        form.setCaloriesKcal(vo.getCaloriesKcal());
        form.setProteinG(vo.getProteinG());
        form.setFatG(vo.getFatG());
        form.setCarbsG(vo.getCarbsG());
        form.setFiberG(vo.getFiberG());
        form.setSodiumMg(vo.getSodiumMg());
        if (vo.getSource() != null) {
            form.setSource(vo.getSource());
            form.setConfidence(vo.getConfidence());
            form.setStatus(vo.getStatus());
        }
        return form;
    }

    private LoginUserVO current(HttpSession session) {
        return (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
