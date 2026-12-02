<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${notice.title}"/> · 福工商干饭雷达</title>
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
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/user/favorites">我的收藏</a>
            </c:if>
            <a href="${ctx}/ranks">榜单</a>
            <a href="${ctx}/pick">摇一摇</a>
            <a href="${ctx}/spots">宝藏</a>
            <a href="${ctx}/buddy">饭搭子</a>
            <c:if test="${bottleEnabled}">
                <a href="${ctx}/bottle">漂流瓶</a>
            </c:if>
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

            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <a class="notice-bell" href="${ctx}/user/center" data-ctx="${ctx}" aria-label="消息通知">
                        通知<span class="notice-badge" data-notice-unread hidden>0</span>
                    </a>
                    <a class="btn btn-ghost btn-sm" href="${ctx}/user/center">${fn:escapeXml(sessionScope.loginUser.nickname)}</a>
                    <a class="btn btn-primary btn-sm" href="${ctx}/logout">退出</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-ghost btn-sm" href="${ctx}/login">登录</a>
                    <a class="btn btn-primary btn-sm" href="${ctx}/register">注册</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>

<main class="container notice-detail">
    <a class="back-link" href="${ctx}/">&larr; 返回首页</a>

    <article class="notice-article">
        <div class="notice-meta">
            <span class="chip"><c:out value="${notice.typeDesc}"/></span>
            <time><c:out value="${notice.createTime}"/></time>
        </div>
        <h1><c:out value="${notice.title}"/></h1>
        <div class="notice-body"><c:out value="${notice.content}"/></div>
    </article>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 课程设计原型</span>
        <span>暖色美食 + 清新圆润 · 后台同一套视觉语言</span>
    </div>
</footer>

<script src="${ctx}/static/js/app.js?v=m10" defer></script>
</body>
</html>
