<%-- 我的饭搭子：我发布的 + 我申请的，展示审核/申请状态。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>我的饭搭子 · 福工商干饭雷达</title>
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
            <a class="active" href="${ctx}/buddy">饭搭子</a>
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/nutrition/today">营养</a>
            </c:if>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/buddy">返回列表</a>
        </div>
    </div>
</header>

<main class="container buddy-page">
    <section class="buddy-hero">
        <div>
            <p class="eyebrow">MY MEAL BUDDIES</p>
            <h1>我的饭搭子</h1>
            <p class="lead">我发起的饭局，以及我申请加入的饭搭子。</p>
        </div>
        <a class="btn btn-primary" href="${ctx}/buddy/new">发布饭搭子</a>
    </section>

    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>

    <section class="card">
        <h2 class="card-title">我发布的（${fn:length(mine)}）</h2>
        <c:choose>
            <c:when test="${empty mine}">
                <div class="empty-state">
                    <p>还没有发起过饭搭子。</p>
                    <p><a class="btn btn-primary btn-sm" href="${ctx}/buddy/new">发布第一条</a></p>
                </div>
            </c:when>
            <c:otherwise>
                <ul class="buddy-mine-list">
                    <c:forEach items="${mine}" var="post">
                        <li>
                            <a href="${ctx}/buddy/${post.id}">
                                <span class="buddy-badge buddy-badge-${post.activityType}">
                                    <c:out value="${post.activityDesc}"/>
                                </span>
                                <strong><c:out value="${post.title}"/></strong>
                                <span class="buddy-status">${post.statusDesc}</span>
                                <span class="muted"><c:out value="${post.startTimeShort}"/>
                                    · ${post.joinedCount}/${post.maxMembers} 人</span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="card">
        <h2 class="card-title">我申请的（${fn:length(applied)}）</h2>
        <c:choose>
            <c:when test="${empty applied}">
                <div class="empty-state">
                    <p>还没有申请过饭搭子。</p>
                    <p><a class="btn btn-ghost btn-sm" href="${ctx}/buddy">去逛逛</a></p>
                </div>
            </c:when>
            <c:otherwise>
                <ul class="buddy-mine-list">
                    <c:forEach items="${applied}" var="post">
                        <li>
                            <a href="${ctx}/buddy/${post.id}">
                                <span class="buddy-badge buddy-badge-${post.activityType}">
                                    <c:out value="${post.activityDesc}"/>
                                </span>
                                <strong><c:out value="${post.title}"/></strong>
                                <span class="buddy-status">
                                    ${post.myApplyStatus == 0 ? '申请待处理' :
                                        post.myApplyStatus == 1 ? '已加入' : '未通过'}
                                </span>
                                <span class="muted">发起人：<c:out value="${post.authorName}"/></span>
                            </a>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<script src="${ctx}/static/js/app.js"></script>
</body>
</html>
