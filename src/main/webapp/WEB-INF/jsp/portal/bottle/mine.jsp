<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>我的漂流瓶 · 福工商干饭雷达</title>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/bottle">去捞瓶子</a>
            <a class="btn btn-primary btn-sm" href="${ctx}/bottle/new">投瓶</a>
        </div>
    </div>
</header>

<main class="container bottle-page">
    <div class="list-head">
        <div>
            <p class="eyebrow">MY BOTTLES</p>
            <h1>我的漂流瓶</h1>
            <p class="muted">审核状态、回应数与过期时间都在这里；收瓶后不再接收新回应。</p>
        </div>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <section class="bottle-section">
        <div class="section-head"><h2>我投出的瓶子</h2></div>
        <c:choose>
            <c:when test="${empty bottles}">
                <div class="empty-state">
                    <p>还没有投过瓶子。</p>
                    <a class="btn btn-primary btn-sm" href="${ctx}/bottle/new">去投一个</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="bottle-grid">
                    <c:forEach items="${bottles}" var="bottle">
                        <article class="bottle-card">
                            <div class="bottle-card-head">
                                <span class="chip chip-brand"><c:out value="${bottle.typeDesc}"/></span>
                                <span class="chip"><c:out value="${bottle.statusDesc}"/></span>
                            </div>
                            <a class="bottle-content" href="${ctx}/bottle/${bottle.id}">
                                <c:out value="${bottle.content}"/>
                            </a>
                            <c:if test="${not empty bottle.auditReason}">
                                <p class="bottle-audit-reason">审核说明：<c:out value="${bottle.auditReason}"/></p>
                            </c:if>
                            <c:if test="${bottle.status == 4}">
                                <form method="post" action="${ctx}/bottle/${bottle.id}/appeal" class="bottle-appeal">
                                    <button class="btn btn-ghost btn-sm" type="submit">对自动驳回结果申诉</button>
                                </form>
                            </c:if>
                            <div class="bottle-card-foot">
                                <span class="muted"><c:out value="${bottle.ageDesc}"/></span>
                                <span class="muted">${bottle.replyCnt} 条回应</span>
                                <a class="btn btn-ghost btn-sm" href="${ctx}/bottle/${bottle.id}">打开</a>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="bottle-section">
        <div class="section-head"><h2>我回应过的瓶子</h2></div>
        <c:choose>
            <c:when test="${empty replied}">
                <p class="muted">还没有回应过别人的瓶子。</p>
            </c:when>
            <c:otherwise>
                <div class="bottle-replies">
                    <c:forEach items="${replied}" var="bottle">
                        <article class="bottle-reply">
                            <div class="bottle-reply-head">
                                <a href="${ctx}/bottle/${bottle.id}"><strong><c:out value="${bottle.typeDesc}"/></strong></a>
                                <span class="muted"><c:out value="${bottle.ageDesc}"/></span>
                                <span class="chip">
                                    <c:choose>
                                        <c:when test="${bottle.myReplyStatus == 1}">回应已展示</c:when>
                                        <c:when test="${bottle.myReplyStatus == 2}">回应已隐藏</c:when>
                                        <c:otherwise>回应待审核</c:otherwise>
                                    </c:choose>
                                </span>
                            </div>
                            <p class="muted">原瓶：<c:out value="${bottle.content}"/></p>
                            <p>我的回应：<c:out value="${bottle.myReplyContent}"/></p>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

</body>
</html>
