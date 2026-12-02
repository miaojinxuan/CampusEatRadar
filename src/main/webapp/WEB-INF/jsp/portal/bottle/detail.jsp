<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>漂流瓶详情 · 福工商干饭雷达</title>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/bottle">返回漂流瓶</a>
        </div>
    </div>
</header>

<main class="container bottle-page">
    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <article class="bottle-detail card">
        <div class="bottle-detail-head">
            <div>
                <span class="chip chip-brand"><c:out value="${bottle.typeDesc}"/></span>
                <span class="chip"><c:out value="${bottle.statusDesc}"/></span>
                <span class="muted"><c:out value="${bottle.ageDesc}"/> · <c:out value="${bottle.authorLabel}"/></span>
            </div>
            <span class="muted">${bottle.replyCnt}/5 条回应</span>
        </div>

        <c:choose>
            <c:when test="${empty bottle.content}">
                <p class="bottle-detail-content muted">瓶子内容已过期清理。</p>
            </c:when>
            <c:otherwise>
                <p class="bottle-detail-content"><c:out value="${bottle.content}"/></p>
            </c:otherwise>
        </c:choose>

        <c:if test="${not empty bottle.dishName}">
            <p class="bottle-dish">关联菜品：
                <c:choose>
                    <c:when test="${not empty bottle.dishId}">
                        <a href="${ctx}/dish/${bottle.dishId}"><c:out value="${bottle.dishName}"/></a>
                    </c:when>
                    <c:otherwise><c:out value="${bottle.dishName}"/></c:otherwise>
                </c:choose>
            </p>
        </c:if>

        <div class="bottle-tags">
            <c:forEach items="${bottle.tags}" var="tag">
                <span class="chip">#<c:out value="${tag.name}"/></span>
            </c:forEach>
        </div>

        <c:if test="${bottle.mine}">
            <div class="bottle-owner-actions">
                <c:if test="${bottle.status == 1}">
                    <form method="post" action="${ctx}/bottle/${bottle.id}/close">
                        <button class="btn btn-ghost btn-sm" type="submit">收瓶，不再接收回应</button>
                    </form>
                </c:if>
                <a class="btn btn-ghost btn-sm" href="${ctx}/bottle/mine">我的漂流瓶</a>
            </div>
        </c:if>
    </article>

    <section class="bottle-section">
        <div class="section-head">
            <h2>瓶中的回应</h2>
            <p class="muted">先审后发；作者可以看到自己瓶子下的待审回应。</p>
        </div>
        <c:choose>
            <c:when test="${empty bottle.replies}">
                <p class="muted">还没有回应，等一位懂你的饭搭子。</p>
            </c:when>
            <c:otherwise>
                <div class="bottle-replies">
                    <c:forEach items="${bottle.replies}" var="reply">
                        <article class="bottle-reply">
                            <div class="bottle-reply-head">
                                <strong><c:out value="${reply.mine ? '我的回应' : reply.authorLabel}"/></strong>
                                <span class="muted"><c:out value="${reply.ageDesc}"/></span>
                                <c:if test="${reply.status != 1}">
                                    <span class="chip"><c:out value="${reply.statusDesc}"/></span>
                                </c:if>
                            </div>
                            <p><c:out value="${reply.content}"/></p>
                            <c:if test="${not empty reply.dishName}">
                                <p class="muted">顺带推荐：<c:out value="${reply.dishName}"/></p>
                            </c:if>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <c:choose>
        <c:when test="${bottle.canReply}">
            <section class="bottle-section">
                <div class="section-head"><h2>回应这个瓶子</h2></div>
                <form class="card bottle-reply-form" method="post" action="${ctx}/bottle/${bottle.id}/reply">
                    <textarea class="form-input" name="content" rows="3" maxlength="60" required
                              placeholder="说说你什么时候去吃、想拼什么菜，最多 60 字"></textarea>
                    <div class="bottle-form-actions">
                        <button class="btn btn-primary" type="submit">提交回应</button>
                    </div>
                </form>
            </section>
        </c:when>
        <c:when test="${bottle.replied and not bottle.mine}">
            <p class="bottle-tip">你已经回应过这个瓶子，等对方或管理员查看。</p>
        </c:when>
        <c:when test="${not bottle.mine and bottle.status != 1}">
            <p class="bottle-tip">这个瓶子已经结束漂流，不能再回应。</p>
        </c:when>
    </c:choose>

    <c:if test="${not bottle.mine}">
        <details class="bottle-report">
            <summary>举报这个瓶子</summary>
            <form method="post" action="${ctx}/bottle/${bottle.id}/report">
                <input class="form-input" name="reason" maxlength="50" required
                       placeholder="请填写 2~50 字原因，例如：广告 / 联系方式 / 与干饭无关">
                <button class="btn btn-ghost btn-sm" type="submit">提交举报</button>
            </form>
        </details>
    </c:if>
</main>

</body>
</html>
