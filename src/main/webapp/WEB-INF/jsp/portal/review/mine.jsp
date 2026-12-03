<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>我的评价 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <link rel="stylesheet" href="${ctx}/static/css/highlight.css?v=20261212">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body>

<header class="site-header">
    <div class="container nav">
        <a class="brand" href="${ctx}/">
            <span class="brand-mark">干</span>
            <span>干饭雷达<small>福工商</small></span>
        </a>
        <nav class="nav-links" aria-label="主导航">
            <a href="${ctx}/">首页</a>
            <a href="${ctx}/dishes">菜品</a>
            <a class="active" href="${ctx}/review/mine">我的评价</a>
            <a href="${ctx}/user/center">个人中心</a>
        </nav>
        <div class="nav-actions">
            <c:if test="${sessionScope.loginUser.role == 'STALL'}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/merchant/dashboard">商家工作台</a>
            </c:if>
            <c:if test="${sessionScope.loginUser.role == 'ADMIN'}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/dashboard">管理后台</a>
            </c:if>
            <c:if test="${empty sessionScope.loginUser}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/login?redirect=/merchant/dashboard">商家入口</a>
            </c:if>

            <a class="btn btn-ghost btn-sm" href="${ctx}/user/center"><c:out value="${sessionScope.loginUser.nickname}"/></a>
            <a class="btn btn-primary btn-sm" href="${ctx}/logout">退出</a>
        </div>
    </div>
</header>

<main class="container review-page">
    <div class="list-head">
        <div>
            <h1>我的评价</h1>
            <p class="muted">共 ${page.total} 条。待审内容只有你自己能看到，审核结果会在这里更新。</p>
        </div>
        <a class="btn btn-primary btn-sm" href="${ctx}/dishes">去写评价</a>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty-state">
                <p>还没有写过评价。</p>
                <p class="muted">去 <a href="${ctx}/dishes">菜品列表</a> 挑一道，说说真实感受。</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="review-list">
                <c:forEach items="${page.list}" var="review">
                    <article class="review-item">
                        <div class="review-head">
                            <div>
                                <h3 class="review-dish">
                                    <a href="${ctx}/dish/${review.dishId}"><c:out value="${review.dishName}"/></a>
                                </h3>
                                <p class="review-loc">
                                    <c:out value="${review.canteenName}"/> · <c:out value="${review.stallName}"/>
                                    · <c:out value="${review.createTime}"/>
                                </p>
                            </div>
                            <div class="review-status-wrap">
                                <c:choose>
                                    <c:when test="${review.deleted == 1}">
                                        <span class="status-chip status-deleted">已删除</span>
                                    </c:when>
                                    <c:when test="${review.auditStatus == 0}">
                                        <span class="status-chip status-pending">审核中</span>
                                    </c:when>
                                    <c:when test="${review.auditStatus == 1}">
                                        <span class="status-chip status-ok">已通过</span>
                                    </c:when>
                                    <c:when test="${review.auditStatus == 2}">
                                        <span class="status-chip status-rejected">未通过</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="status-chip status-deleted">已屏蔽</span>
                                    </c:otherwise>
                                </c:choose>
                                <c:set var="trustReview" value="${review}"/>
                                <%@ include file="../common/highlight-review-trust.jsp" %>
                                <span class="review-score-inline">
                                    <span class="stars">
                                        <c:forEach begin="1" end="${review.scoreOverall}">★</c:forEach>
                                        <c:forEach begin="1" end="${5 - review.scoreOverall}"><span class="star-off">★</span></c:forEach>
                                    </span>
                                    ${review.scoreOverall}.0
                                </span>
                            </div>
                        </div>

                        <c:if test="${review.auditStatus == 2 and not empty review.rejectReason}">
                            <p class="reject-note">驳回原因：<c:out value="${review.rejectReason}"/></p>
                        </c:if>
                        <c:if test="${review.auditStatus == 2}">
                            <form class="review-appeal" method="post" action="${ctx}/review/${review.id}/appeal">
                                <input class="form-input form-input-sm" type="text" name="reason"
                                       maxlength="300" required placeholder="认为被误判？填写申诉理由">
                                <button class="btn btn-ghost btn-sm" type="submit">申诉</button>
                            </form>
                        </c:if>

                        <c:if test="${not empty review.content}">
                            <p class="review-content"><c:out value="${review.content}"/></p>
                        </c:if>

                        <c:if test="${not empty review.tags}">
                            <div class="chip-row review-tags">
                                <c:forEach items="${fn:split(review.tags, ',')}" var="tag">
                                    <c:if test="${not empty fn:trim(tag)}">
                                        <span class="chip"><c:out value="${fn:trim(tag)}"/></span>
                                    </c:if>
                                </c:forEach>
                            </div>
                        </c:if>

                        <c:if test="${not empty review.imageUrls}">
                            <div class="review-images">
                                <c:forEach items="${fn:split(review.imageUrls, ',')}" var="img">
                                    <c:if test="${not empty fn:trim(img)}">
                                        <img src="${ctx}${fn:trim(img)}" alt="评价图片">
                                    </c:if>
                                </c:forEach>
                            </div>
                        </c:if>

                        <div class="review-actions">
                            <c:choose>
                                <c:when test="${review.deleted == 1 and review.canRestore}">
                                    <form method="post" action="${ctx}/review/${review.id}/restore">
                                        <button class="btn btn-primary btn-sm" type="submit">撤销删除（5 秒内）</button>
                                    </form>
                                </c:when>
                                <c:when test="${review.deleted == 1}">
                                    <span class="muted">已删除，撤销窗口已过。</span>
                                </c:when>
                                <c:otherwise>
                                    <form method="post" action="${ctx}/review/${review.id}/delete">
                                        <button class="btn btn-ghost btn-sm" type="submit">删除</button>
                                    </form>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </article>
                </c:forEach>
            </div>

            <c:if test="${page.totalPages > 1}">
                <c:url var="prevUrl" value="/review/mine">
                    <c:param name="pageNum" value="${page.pageNum - 1}"/>
                </c:url>
                <c:url var="nextUrl" value="/review/mine">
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
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达</span>
        <span>评价审核通过后才会公开展示</span>
    </div>
</footer>

</body>
</html>
