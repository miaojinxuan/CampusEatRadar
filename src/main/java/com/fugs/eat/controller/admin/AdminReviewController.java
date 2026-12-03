package com.fugs.eat.controller.admin;

import com.fugs.eat.common.annotation.RequireRole;
import com.fugs.eat.common.enums.RoleEnum;
import com.fugs.eat.common.exception.BusinessException;
import com.fugs.eat.common.result.PageResult;
import com.fugs.eat.common.result.ResultCode;
import com.fugs.eat.dto.ReviewAuditDTO;
import com.fugs.eat.dto.ReviewQueryDTO;
import com.fugs.eat.service.ReviewService;
import com.fugs.eat.vo.AuditItemVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpServletResponse;

/**
 * 后台评价审核（管理员），前缀 /admin/reviews，类级 @RequireRole(ADMIN)。
 * 默认只查待审（status=0）；通过 / 驳回会重算菜品评分并通知作者。
 */
@Controller
@RequestMapping("/admin")
@RequireRole({RoleEnum.ADMIN})
public class AdminReviewController {

    @Autowired
    private ReviewService reviewService;

    @GetMapping("/reviews")
    public String list(ReviewQueryDTO query, Model model) {
        if (query.getStatus() == null) {
            query.setStatus(0);
        }
        if (query.getPageSize() <= 0 || query.getPageSize() > 20) {
            query.setPageSize(10);
        }
        PageResult<AuditItemVO> page = reviewService.auditQueue(query);
        model.addAttribute("page", page);
        model.addAttribute("query", query);
        model.addAttribute("replies", reviewService.pendingReplies());
        return "admin/review_audit";
    }

    /** 评价回复审核：pass=true 展示，否则驳回。 */
    @PostMapping("/review/reply/{id}/audit")
    public String auditReply(@PathVariable Long id,
                             @RequestParam boolean pass,
                             @RequestParam(defaultValue = "0") Integer status,
                             RedirectAttributes redirectAttributes) {
        try {
            reviewService.auditReply(id, pass);
            redirectAttributes.addFlashAttribute("message", pass ? "回复已通过。" : "回复已驳回。");
        } catch (BusinessException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reviews?status=" + status;
    }

    /** dto.target：1 通过、否则驳回；权限不足 403，其余错误回显后回原列表。 */
    @PostMapping("/review/{id}/audit")
    public String audit(@PathVariable Long id,
                        ReviewAuditDTO dto,
                        @RequestParam(defaultValue = "0") Integer status,
                        RedirectAttributes redirectAttributes,
                        HttpServletResponse response) throws Exception {
        try {
            reviewService.audit(id, dto);
            redirectAttributes.addFlashAttribute("message",
                    dto.getTarget() != null && dto.getTarget() == 1 ? "评价已通过。" : "评价已驳回。");
        } catch (BusinessException e) {
            if (e.getCode() == ResultCode.FORBIDDEN.getCode()) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return null;
            }
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/admin/reviews?status=" + status;
    }
}
