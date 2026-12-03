<%--
    评价可信度徽章：服务端已把 trustLevel / trustLabel 写入评价 VO。
    引入前设置 trustReview（ReviewVO 或 AuditItemVO）。
--%>
<c:if test="${highlightEnabled and highlightReviewTrustEnabled and not empty trustReview.trustLabel}">
    <span class="hl-trust hl-trust-${trustReview.trustLevel}"
          title="依据审核风险分、信用分与社区反馈计算">${trustReview.trustLabel}</span>
</c:if>
