package com.fugs.eat.controller.admin;

import com.alibaba.excel.EasyExcel;
import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.constant.SessionKey;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.dto.DishQueryDTO;
import com.fugs.eat.entity.Canteen;
import com.fugs.eat.service.DishService;
import com.fugs.eat.service.OperationLogService;
import com.fugs.eat.vo.DishCardVO;
import com.fugs.eat.vo.DishExportVO;
import com.fugs.eat.vo.LoginUserVO;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * 菜品 Excel 导出（管理员），GET /admin/export/dish，类级 @RequireRole(ADMIN)。
 *
 * <p>该路径额外挂了 ReauthInterceptor：需 5 分钟内完成过二次认证，否则 403。
 * 直接向响应流写 xlsx，不返回视图；导出前记录操作日志与行数。</p>
 */
@Controller
@RequestMapping("/admin")
@RequireRole(RoleEnum.ADMIN)
public class AdminExportController {

    private static final Logger log = LoggerFactory.getLogger(AdminExportController.class);

    @Autowired
    private DishService dishService;

    @Autowired
    private OperationLogService operationLogService;

    /** 响应头（含 UTF-8 文件名）必须在写流之前设置；筛选条件与列表页共用。 */
    @GetMapping("/export/dish")
    public void exportDish(DishQueryDTO query, HttpSession session,
                           HttpServletRequest request, HttpServletResponse response) throws IOException {
        List<DishCardVO> rows = dishService.listForExport(query);
        List<DishExportVO> data = new ArrayList<>(rows.size());
        for (DishCardVO row : rows) {
            data.add(DishExportVO.from(row));
        }

        String fileName = "菜品" + canteenSuffix(query.getCanteenId()) + "_"
                + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE) + ".xlsx";
        String encoded = URLEncoder.encode(fileName, "UTF-8").replaceAll("\\+", "%20");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("UTF-8");
        response.setHeader("Content-Disposition", "attachment;filename*=UTF-8''" + encoded);

        log.info("导出菜品 Excel: operatorId={}, ip={}, rows={}, canteenId={}, stallId={}, keyword={}",
                operatorId(session), request.getRemoteAddr(), data.size(),
                query.getCanteenId(), query.getStallId(), query.getKeyword());
        operationLogService.record("export", "dish", null,
                "导出菜品 " + data.size() + " 行，canteenId=" + query.getCanteenId()
                        + ", stallId=" + query.getStallId() + ", keyword=" + query.getKeyword(),
                currentUser(session), request.getRemoteAddr());

        EasyExcel.write(response.getOutputStream(), DishExportVO.class)
                .sheet("菜品")
                .doWrite(data);
    }

    private String canteenSuffix(Integer canteenId) {
        if (canteenId == null) {
            return "";
        }
        for (Canteen canteen : dishService.listCanteens()) {
            if (canteenId.equals(canteen.getId())) {
                return "_" + canteen.getName();
            }
        }
        return "";
    }

    private Long operatorId(HttpSession session) {
        LoginUserVO user = currentUser(session);
        return user == null ? null : user.getId();
    }

    private LoginUserVO currentUser(HttpSession session) {
        return session == null
                ? null
                : (LoginUserVO) session.getAttribute(SessionKey.LOGIN_USER);
    }
}
