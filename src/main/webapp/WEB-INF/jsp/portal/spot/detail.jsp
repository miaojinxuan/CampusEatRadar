<%-- 校外宝藏详情：公开页；仅展示已发布记录，投票需登录，交互由 spot.js 绑定。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${spot.name}"/> · 校外宝藏</title>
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

            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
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

<main class="container spot-detail-page">
    <a class="auth-back" href="${ctx}/spots">← 返回宝藏列表</a>

    <section class="spot-detail-head">
        <div>
            <p class="eyebrow">HIDDEN GEM</p>
            <h1><c:out value="${spot.name}"/></h1>
            <p class="muted">
                <c:out value="${spot.categoryDesc}"/> · <c:out value="${spot.areaTypeDesc}"/>
                <c:if test="${not empty spot.priceAvg}">
                    · 人均 ¥<fmt:formatNumber value="${spot.priceAvg}" pattern="0.##"/>
                </c:if>
                <c:if test="${not empty spot.openTime}"> · <c:out value="${spot.openTime}"/></c:if>
            </p>
            <p>
                <strong>地址：</strong><c:out value="${spot.address}"/>
                <c:if test="${not empty spot.landmark}">
                    <span class="muted">（<c:out value="${spot.landmark}"/>）</span>
                </c:if>
            </p>
            <p class="muted">投稿人：<c:out value="${spot.submitterName}"/> · <c:out value="${spot.createTime}"/></p>
        </div>
        <div class="spot-vote-box">
            <div class="spot-vote-counts">
                <span>想去 <strong data-want-count>${spot.wantCnt}</strong></span>
                <span>吃过 <strong data-been-count>${spot.beenCnt}</strong></span>
            </div>
            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <div class="spot-vote-actions" data-spot-id="${spot.id}" data-ctx="${ctx}">
                        <button class="btn btn-ghost btn-sm vote-btn ${spot.myVote == 1 ? 'is-active' : ''}"
                                type="button" data-vote="1">想去</button>
                        <button class="btn btn-ghost btn-sm vote-btn ${spot.myVote == 2 ? 'is-active' : ''}"
                                type="button" data-vote="2">吃过</button>
                    </div>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-primary btn-sm" href="${ctx}/login?redirect=%2Fspots%2F${spot.id}">登录后投票</a>
                </c:otherwise>
            </c:choose>
            <p class="form-help" id="voteHint">同一用户重复点同一项会取消投票。</p>
        </div>
    </section>

    <section class="spot-gallery">
        <c:choose>
            <c:when test="${not empty spot.images}">
                <c:forEach items="${spot.images}" var="img">
                    <img src="${ctx}${fn:escapeXml(img)}" alt="${fn:escapeXml(spot.name)}">
                </c:forEach>
            </c:when>
            <c:when test="${not empty spot.coverUrl}">
                <img src="${ctx}${fn:escapeXml(spot.coverUrl)}" alt="${fn:escapeXml(spot.name)}">
            </c:when>
            <c:otherwise>
                <div class="spot-cover spot-cover-large">
                    <span class="spot-cover-char">${fn:substring(spot.name, 0, 1)}</span>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="spot-reason-card">
        <h2>为什么推荐</h2>
        <p><c:out value="${spot.reason}"/></p>
    </section>

    <p class="muted">发现信息有误？<a href="${ctx}/spot/submit">再投一家</a>，或联系管理员处理。</p>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 校外宝藏</span>
        <span>学生投稿 + 管理员审核</span>
    </div>
</footer>

<script src="${ctx}/static/js/spot.js?v=m11" defer></script>
<script src="${ctx}/static/js/app.js?v=m11" defer></script>
</body>
</html>
