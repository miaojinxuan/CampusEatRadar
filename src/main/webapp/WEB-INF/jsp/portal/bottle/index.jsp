<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>干饭漂流瓶 · 福工商干饭雷达</title>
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
            <a href="${ctx}/ranks">榜单</a>
            <a href="${ctx}/pick">摇一摇</a>
            <a href="${ctx}/spots">宝藏</a>
            <a href="${ctx}/buddy">饭搭子</a>
            <a class="active" href="${ctx}/bottle">漂流瓶</a>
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

<main class="container bottle-page">
    <section class="bottle-hero">
        <div>
            <p class="eyebrow">DRIFT BOTTLE</p>
            <h1>干饭漂流瓶</h1>
            <p class="lead">把想吃、想推荐、想约饭写进瓶子，交给同校同学。匿名只隐藏身份，站内互动，不留联系方式。</p>
        </div>
        <div class="bottle-hero-actions">
            <a class="btn btn-primary" href="${ctx}/bottle/new">投一个瓶子</a>
            <a class="btn btn-ghost" href="${ctx}/bottle/mine">我的漂流瓶</a>
        </div>
    </section>

    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <section class="bottle-rules">
        <span>规则</span>
        <p>每人每天可捞 3 个瓶子、换 5 次；每瓶最多 5 条回应；内容先审后发，举报满 3 次自动下线。</p>
    </section>

    <c:set var="wishScope" value="portal"/>
    <%@ include file="../common/highlight-wish-board.jsp" %>

    <div class="section-head bottle-list-head">
        <div>
            <h2>今天捞到的瓶子</h2>
            <p class="muted">同食堂、共同口味标签、刚投出的瓶子会优先出现。</p>
        </div>
        <button class="btn btn-ghost btn-sm" type="button" id="bottleRefresh"
                data-ctx="${ctx}">换一批</button>
    </div>

    <section class="bottle-grid" aria-label="今日漂流瓶">
        <c:choose>
            <c:when test="${empty bottles}">
                <div class="empty-state bottle-empty">
                    <p>海里暂时没有新瓶子。</p>
                    <p class="muted">你可以先投一个，或过一会儿再来换一批。</p>
                    <a class="btn btn-primary btn-sm" href="${ctx}/bottle/new">去投瓶</a>
                </div>
            </c:when>
            <c:otherwise>
                <c:forEach items="${bottles}" var="bottle">
                    <article class="bottle-card">
                        <div class="bottle-card-head">
                            <span class="chip chip-brand"><c:out value="${bottle.typeDesc}"/></span>
                            <span class="muted"><c:out value="${bottle.ageDesc}"/></span>
                        </div>
                        <a class="bottle-content" href="${ctx}/bottle/${bottle.id}">
                            <c:out value="${bottle.content}"/>
                        </a>
                        <c:if test="${not empty bottle.dishName}">
                            <p class="bottle-dish">关联菜品：<c:out value="${bottle.dishName}"/></p>
                        </c:if>
                        <div class="bottle-tags">
                            <c:forEach items="${bottle.tags}" var="tag">
                                <span class="chip">#<c:out value="${tag.name}"/></span>
                            </c:forEach>
                        </div>
                        <div class="bottle-card-foot">
                            <span class="muted"><c:out value="${bottle.authorLabel}"/></span>
                            <span class="muted">${bottle.replyCnt} 条回应</span>
                            <a class="btn btn-ghost btn-sm" href="${ctx}/bottle/${bottle.id}">打开</a>
                        </div>
                    </article>
                </c:forEach>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 漂流瓶</span>
        <span>只聊干饭，不留联系方式</span>
    </div>
</footer>

<script src="${ctx}/static/js/bottle.js?v=m15" defer></script>
<script src="${ctx}/static/js/highlight-wish.js?v=20261210" defer></script>
</body>
</html>
