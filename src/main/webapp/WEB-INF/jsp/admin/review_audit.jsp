<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>评价审核 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261213">
    <link rel="stylesheet" href="${ctx}/static/css/highlight.css?v=20261212">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="reviews"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>评价审核</h1>
                <p class="muted">共 ${page.total} 条，当前第 ${page.pageNum} / ${page.totalPages} 页。通过后才会展示并计分。</p>
            </div>
            <div class="admin-topbar-actions">
                <span class="muted"><c:out value="${sessionScope.loginUser.nickname}"/></span>
                <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
            </div>
        </div>

        <c:if test="${not empty message}">
            <div class="alert alert-success"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <div class="audit-toolbar">
            <nav class="audit-tabs" aria-label="审核状态">
                <a class="<c:if test='${query.status == 0}'>active</c:if>" href="${ctx}/admin/reviews?status=0">待审核</a>
                <a class="<c:if test='${query.status == 1}'>active</c:if>" href="${ctx}/admin/reviews?status=1">已通过</a>
                <a class="<c:if test='${query.status == 2}'>active</c:if>" href="${ctx}/admin/reviews?status=2">未通过</a>
            </nav>
            <nav class="audit-tabs audit-tabs-source" aria-label="审核来源">
                <a class="${empty query.source ? 'active' : ''}" href="${ctx}/admin/reviews?status=${query.status}">全部来源</a>
                <a class="${query.source == 1 ? 'active' : ''}" href="${ctx}/admin/reviews?status=${query.status}&source=1">自动</a>
                <a class="${query.source == 2 ? 'active' : ''}" href="${ctx}/admin/reviews?status=${query.status}&source=2">人工</a>
                <a class="${query.source == 3 ? 'active' : ''}" href="${ctx}/admin/reviews?status=${query.status}&source=3">申诉</a>
                <a class="${query.source == 4 ? 'active' : ''}" href="${ctx}/admin/reviews?status=${query.status}&source=4">抽检</a>
            </nav>
        </div>
        <p class="muted audit-hint">快捷键：A 通过当前第一条，R 聚焦驳回理由输入框。</p>

        <c:choose>
            <c:when test="${empty page.list}">
                <div class="admin-card">
                    <div class="empty-state">当前没有需要处理的评价。</div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="audit-list">
                    <c:forEach items="${page.list}" var="item">
                        <article class="audit-card">
                            <div class="audit-head">
                                <div>
                                    <h3 class="audit-dish">
                                        <c:out value="${item.dishName}"/>
                                        <span class="muted">
                                            <c:out value="${item.canteenName}"/> · <c:out value="${item.stallName}"/>
                                        </span>
                                    </h3>
                                    <p class="audit-meta">
                                        评价人 <c:out value="${item.nickname}"/> · <c:out value="${item.createTime}"/>
                                        <c:if test="${not empty item.riskScore}">
                                            · 风险分 <strong>${item.riskScore}</strong>
                                            · <c:out value="${item.moderationSourceDesc}"/>
                                        </c:if>
                                    </p>
                                    <c:set var="trustReview" value="${item}"/>
                                    <%@ include file="../portal/common/highlight-review-trust.jsp" %>
                                    <c:if test="${not empty item.moderationReason}">
                                        <p class="audit-meta muted">命中：<c:out value="${item.moderationReason}"/></p>
                                    </c:if>
                                </div>
                                <div class="review-score">
                                    <span class="stars">
                                        <c:forEach begin="1" end="${item.scoreOverall}">★</c:forEach>
                                        <c:forEach begin="1" end="${5 - item.scoreOverall}"><span class="star-off">★</span></c:forEach>
                                    </span>
                                    <strong>${item.scoreOverall}.0</strong>
                                </div>
                            </div>

                            <c:if test="${not empty item.content}">
                                <p class="audit-content"><c:out value="${item.content}"/></p>
                            </c:if>

                            <c:if test="${not empty item.tags}">
                                <div class="chip-row review-tags">
                                    <c:forEach items="${fn:split(item.tags, ',')}" var="tag">
                                        <c:if test="${not empty fn:trim(tag)}">
                                            <span class="chip"><c:out value="${fn:trim(tag)}"/></span>
                                        </c:if>
                                    </c:forEach>
                                </div>
                            </c:if>

                            <c:if test="${not empty item.imageUrls}">
                                <div class="audit-images">
                                    <c:forEach items="${fn:split(item.imageUrls, ',')}" var="img">
                                        <c:if test="${not empty fn:trim(img)}">
                                            <img src="${ctx}${fn:trim(img)}" alt="评价图片">
                                        </c:if>
                                    </c:forEach>
                                </div>
                            </c:if>

                            <c:choose>
                                <c:when test="${item.auditStatus == 0}">
                                    <div class="audit-actions">
                                        <form class="approve-form" method="post" action="${ctx}/admin/review/${item.id}/audit">
                                            <input type="hidden" name="status" value="${query.status}">
                                            <input type="hidden" name="target" value="1">
                                            <button class="btn btn-primary btn-sm" type="submit">通过</button>
                                        </form>
                                        <form class="reject-form" method="post" action="${ctx}/admin/review/${item.id}/audit">
                                            <input type="hidden" name="status" value="${query.status}">
                                            <input type="hidden" name="target" value="2">
                                            <input class="form-input form-input-sm" type="text" name="reason"
                                                   maxlength="100" required placeholder="驳回理由（必填）">
                                            <button class="btn btn-ghost btn-sm" type="submit">驳回</button>
                                        </form>
                                    </div>
                                </c:when>
                                <c:otherwise>
                                    <div class="audit-actions">
                                        <c:choose>
                                            <c:when test="${item.auditStatus == 1}">
                                                <span class="status status-ok">已通过</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status status-danger">未通过</span>
                                            </c:otherwise>
                                        </c:choose>
                                        <c:if test="${not empty item.rejectReason}">
                                            <span class="muted">理由：<c:out value="${item.rejectReason}"/></span>
                                        </c:if>
                                    </div>
                                </c:otherwise>
                            </c:choose>
                        </article>
                    </c:forEach>
                </div>

                <c:if test="${page.totalPages > 1}">
                    <c:url var="prevUrl" value="/admin/reviews">
                        <c:param name="status" value="${query.status}"/>
                        <c:param name="pageNum" value="${page.pageNum - 1}"/>
                    </c:url>
                    <c:url var="nextUrl" value="/admin/reviews">
                        <c:param name="status" value="${query.status}"/>
                        <c:param name="pageNum" value="${page.pageNum + 1}"/>
                    </c:url>
                    <div class="pagination">
                        <c:if test="${page.pageNum > 1}">
                            <a href="${prevUrl}">上一页</a>
                        </c:if>
                        <span>第 ${page.pageNum} / ${page.totalPages} 页</span>
                        <c:if test="${page.pageNum < page.totalPages}">
                            <a href="${nextUrl}">下一页</a>
                        </c:if>
                    </div>
                </c:if>
            </c:otherwise>
        </c:choose>

        <section class="admin-card">
            <div class="section-head">
                <h2>待审评价回复</h2>
                <p class="muted">低风险回复直接展示；灰区回复在这里人工确认。</p>
            </div>
            <div class="table-scroll">
                <table class="admin-table">
                    <thead>
                    <tr><th>ID</th><th>评价</th><th>菜品</th><th>回复人</th><th>内容</th><th>风险</th><th>命中</th><th>操作</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${replies}" var="reply">
                        <tr>
                            <td>${reply.id}</td>
                            <td>评价 #${reply.reviewId}</td>
                            <td><c:out value="${reply.dishName}"/></td>
                            <td><c:out value="${reply.nickname}"/></td>
                            <td class="cell-wrap"><c:out value="${reply.content}"/></td>
                            <td>${reply.riskScore}<c:if test="${not empty reply.moderationSourceDesc}">
                                · <c:out value="${reply.moderationSourceDesc}"/></c:if></td>
                            <td class="cell-wrap"><c:out value="${reply.moderationReason}"/></td>
                            <td class="cell-actions">
                                <form method="post" action="${ctx}/admin/review/reply/${reply.id}/audit">
                                    <input type="hidden" name="pass" value="true">
                                    <input type="hidden" name="status" value="${query.status}">
                                    <button class="btn btn-primary btn-sm" type="submit">通过</button>
                                </form>
                                <form method="post" action="${ctx}/admin/review/reply/${reply.id}/audit">
                                    <input type="hidden" name="pass" value="false">
                                    <input type="hidden" name="status" value="${query.status}">
                                    <button class="btn btn-ghost btn-sm" type="submit">驳回</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty replies}">
                        <tr><td colspan="8" class="muted">没有待审回复</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</div>

<script src="${ctx}/static/js/audit.js" defer></script>
</body>
</html>
