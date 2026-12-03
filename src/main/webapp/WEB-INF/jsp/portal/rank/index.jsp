<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>
        <c:choose>
            <c:when test="${type == 'hot'}">热度榜</c:when>
            <c:when test="${type == 'value'}">性价比榜</c:when>
            <c:otherwise>口碑榜</c:otherwise>
        </c:choose>
        · 福工商干饭雷达
    </title>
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
            <a class="active" href="${ctx}/ranks">榜单</a>
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/review/mine">我的评价</a>
            </c:if>
            <a href="${ctx}/pick">摇一摇</a>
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
                    <a class="btn btn-ghost btn-sm" href="${ctx}/user/center"><c:out value="${sessionScope.loginUser.nickname}"/></a>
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

<main class="container rank-page">
    <div class="list-head">
        <div>
            <p class="eyebrow">福工商 · 吃出来的榜单</p>
            <h1>
                <c:choose>
                    <c:when test="${type == 'hot'}">热度榜</c:when>
                    <c:when test="${type == 'value'}">性价比榜</c:when>
                    <c:otherwise>口碑榜</c:otherwise>
                </c:choose>
            </h1>
            <p class="muted">
                基于有效评价计算；口碑榜与性价比榜至少 ${minReviews} 条评价才入榜。
            </p>
        </div>
        <a class="btn btn-ghost btn-sm" href="${ctx}/rank/rule">榜单规则</a>
    </div>

    <nav class="rank-tabs" aria-label="榜单切换">
        <a class="<c:if test='${type == "rating"}'>active</c:if>" href="${ctx}/ranks?type=rating">口碑榜</a>
        <a class="<c:if test='${type == "hot"}'>active</c:if>" href="${ctx}/ranks?type=hot">热度榜</a>
        <a class="<c:if test='${type == "value"}'>active</c:if>" href="${ctx}/ranks?type=value">性价比榜</a>
    </nav>

    <%@ include file="../common/highlight-combo-rank.jsp" %>

    <c:choose>
        <c:when test="${empty items}">
            <div class="empty-state">
                <p>这个榜还没有符合条件的数据。</p>
                <p class="muted">口碑榜和性价比榜需要至少 ${minReviews} 条有效评价，去 <a href="${ctx}/dishes">菜品页</a> 写第一条评价吧。</p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="rank-list">
                <c:forEach items="${items}" var="item">
                    <a class="rank-item" href="${ctx}/dish/${item.dishId}">
                        <span class="rank-no <c:if test='${item.rankNo <= 3}'>rank-no-top</c:if>">${item.rankNo}</span>

                        <span class="rank-cover">
                            <c:choose>
                                <c:when test="${not empty item.imageUrl}">
                                    <img src="${ctx}${item.imageUrl}" alt="${fn:escapeXml(item.name)}">
                                </c:when>
                                <c:otherwise>
                                    <span class="rank-cover-char">${fn:substring(item.name, 0, 1)}</span>
                                </c:otherwise>
                            </c:choose>
                        </span>

                        <span class="rank-body">
                            <strong class="rank-name"><c:out value="${item.name}"/></strong>
                            <span class="rank-loc">
                                <c:out value="${item.canteenName}"/> · ${item.floorNo}F · <c:out value="${item.stallName}"/>
                            </span>
                            <span class="rank-metrics">
                                <c:choose>
                                    <c:when test="${type == 'hot'}">
                                        <span class="rank-big">${item.pickCnt}</span>
                                        <span>近 7 天被摇中</span>
                                        <span class="rank-dot">·</span>
                                        <span>${item.scoreCnt} 条评价</span>
                                    </c:when>
                                    <c:when test="${type == 'value'}">
                                        <span class="rank-big">${item.rankScore}</span>
                                        <span>性价比</span>
                                        <span class="rank-dot">·</span>
                                        <span>均分 ${item.avgScore}</span>
                                    </c:when>
                                    <c:otherwise>
                                        <span class="rank-big">${item.bayesScore}</span>
                                        <span>口碑分</span>
                                        <span class="rank-dot">·</span>
                                        <span>${item.scoreCnt} 条评价</span>
                                    </c:otherwise>
                                </c:choose>
                            </span>
                        </span>

                        <span class="rank-price">&yen;${item.price}</span>
                    </a>
                </c:forEach>
            </div>
        </c:otherwise>
    </c:choose>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 榜单每日 03:10 全站重算</span>
        <span><a href="${ctx}/rank/rule">口径说明</a></span>
    </div>
</footer>

<script src="${ctx}/static/js/highlight-combo.js?v=20261210" defer></script>
</body>
</html>
