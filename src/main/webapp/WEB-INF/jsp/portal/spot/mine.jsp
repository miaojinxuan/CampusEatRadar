<%-- 我的宝藏投稿：登录页；展示待审/发布/驳回/合并/下线状态与驳回原因。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>我的宝藏投稿 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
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
            <a href="${ctx}/ranks">榜单</a>
            <a href="${ctx}/pick">摇一摇</a>
            <a href="${ctx}/spots">宝藏</a>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/user/center">个人中心</a>
            <a class="btn btn-primary btn-sm" href="${ctx}/spot/submit">再投一家</a>
        </div>
    </div>
</header>

<main class="container spot-page">
    <div class="section-head">
        <p class="eyebrow">MY SUBMISSIONS</p>
        <h1>我的宝藏投稿</h1>
        <p>审核结果会同步到站内信；被驳回的可以按原因修改后重新投稿。</p>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>

    <c:choose>
        <c:when test="${empty spots}">
            <div class="empty-state">
                <p>还没有投稿记录。</p>
                <p><a class="btn btn-primary btn-sm" href="${ctx}/spot/submit">投稿第一家</a></p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="spot-mine-list">
                <c:forEach items="${spots}" var="spot">
                    <article class="card spot-mine-item">
                        <div class="spot-mine-head">
                            <div>
                                <h3>
                                    <c:choose>
                                        <c:when test="${spot.status == 1}">
                                            <a href="${ctx}/spots/${spot.id}"><c:out value="${spot.name}"/></a>
                                        </c:when>
                                        <c:otherwise><c:out value="${spot.name}"/></c:otherwise>
                                    </c:choose>
                                </h3>
                                <p class="muted">
                                    <c:out value="${spot.categoryDesc}"/> · <c:out value="${spot.address}"/>
                                    · <c:out value="${spot.createTime}"/>
                                </p>
                            </div>
                            <span class="status-chip ${spot.status == 1 ? 'status-ok' : (spot.status == 0 ? 'status-pending' : 'status-rejected')}">
                                <c:out value="${spot.statusDesc}"/>
                            </span>
                        </div>
                        <p class="spot-reason"><c:out value="${spot.reason}"/></p>
                        <c:if test="${spot.status == 2 and not empty spot.rejectReason}">
                            <p class="alert alert-error">驳回原因：<c:out value="${spot.rejectReason}"/></p>
                        </c:if>
                        <div class="spot-meta">
                            <span>想去 <strong>${spot.wantCnt}</strong></span>
                            <span>吃过 <strong>${spot.beenCnt}</strong></span>
                            <c:if test="${spot.status == 1}">
                                <a href="${ctx}/spots/${spot.id}">查看详情 →</a>
                            </c:if>
                        </div>
                    </article>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 校外宝藏</span>
        <span>学生投稿 + 管理员审核</span>
    </div>
</footer>

<script src="${ctx}/static/js/app.js?v=m11" defer></script>
</body>
</html>
