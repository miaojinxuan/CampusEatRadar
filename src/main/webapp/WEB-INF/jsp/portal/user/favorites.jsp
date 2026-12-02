<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>我的收藏 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=20261202">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body data-ctx="${ctx}">

<header class="site-header">
    <div class="container nav">
        <a class="brand" href="${ctx}/">
            <span class="brand-mark">干</span>
            <span>干饭雷达<small>福工商</small></span>
        </a>
        <nav class="nav-links" aria-label="主导航">
            <a href="${ctx}/">首页</a>
            <a href="${ctx}/dishes">菜品</a>
            <a href="${ctx}/user/favorites" class="active">我的收藏</a>
            <a href="${ctx}/ranks">榜单</a>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/user/center">${fn:escapeXml(sessionScope.loginUser.nickname)}</a>
            <a class="btn btn-primary btn-sm" href="${ctx}/logout">退出</a>
        </div>
    </div>
</header>

<main class="container fav-page">
    <div class="fav-hero">
        <div>
            <p class="eyebrow">MY FAVORITES</p>
            <h1>我的收藏</h1>
            <p class="muted">按收藏时间倒序，共 ${favoriteCount} 道菜；下架菜品会置灰保留，避免误以为丢了。</p>
        </div>
        <div>
            <a class="btn btn-primary btn-sm" href="${ctx}/dishes">去逛菜品</a>
        </div>
    </div>

    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty-state">
                <p>还没有收藏，去列表里点个心吧。</p>
                <p class="muted">看到想吃的菜，点一下卡片右上角的心形就会出现在这里。</p>
                <p><a class="btn btn-primary btn-sm" href="${ctx}/dishes">去逛菜品</a></p>
            </div>
        </c:when>
        <c:otherwise>
            <c:forEach items="${groups}" var="entry">
                <section class="fav-group" aria-label="<c:out value='${entry.key}'/>">
                    <div class="fav-group-head">
                        <h2><c:out value="${entry.key}"/></h2>
                        <span class="muted">${fn:length(entry.value)} 道</span>
                    </div>
                    <div class="dish-grid">
                        <c:forEach items="${entry.value}" var="dish">
                            <div class="dish-card-wrap">
                                <a class="dish-card" href="${ctx}/dish/${dish.id}">
                                    <div class="dish-thumb">
                                        <c:choose>
                                            <c:when test="${not empty dish.imageUrl}">
                                                <img src="${ctx}${dish.imageUrl}" alt="${fn:escapeXml(dish.name)}" loading="lazy">
                                            </c:when>
                                            <c:otherwise>
                                                <span class="thumb-char">${fn:substring(dish.name, 0, 1)}</span>
                                            </c:otherwise>
                                        </c:choose>
                                        <c:if test="${dish.status == 0}">
                                            <span class="soldout soldout-left">已下架</span>
                                        </c:if>
                                        <c:if test="${dish.status == 2}">
                                            <span class="soldout soldout-left">售罄</span>
                                        </c:if>
                                    </div>
                                    <div class="dish-body">
                                        <div class="dish-title">
                                            <h3><c:out value="${dish.name}"/></h3>
                                            <span class="price">&yen;${dish.price}</span>
                                        </div>
                                        <p class="dish-loc">
                                            <c:out value="${dish.canteenName}"/> · ${dish.floorNo}F · <c:out value="${dish.stallName}"/>
                                        </p>
                                        <div class="dish-score">
                                            <c:choose>
                                                <c:when test="${empty dish.avgScore}">
                                                    <span class="muted">还没有评价</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <strong>${dish.avgScore}</strong>
                                                    <span class="muted">${dish.scoreCnt} 条评价</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </div>
                                    </div>
                                </a>
                                <button class="card-fav is-on" type="button"
                                        data-dish-id="${dish.id}" data-ctx="${ctx}"
                                        data-fav="1" data-favorites-page="1"
                                        aria-pressed="true" aria-label="取消收藏">
                                    <span aria-hidden="true">&#9829;</span>
                                </button>
                            </div>
                        </c:forEach>
                    </div>
                </section>
            </c:forEach>

            <c:if test="${page.totalPages > 1}">
                <c:url var="prevUrl" value="/user/favorites">
                    <c:param name="pageNum" value="${page.pageNum - 1}"/>
                </c:url>
                <c:url var="nextUrl" value="/user/favorites">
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

    <p class="fav-tip">提示：取消收藏后 3 秒内可以点「撤销」恢复。</p>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 我的收藏</span>
        <span>共 ${page.total} 道菜</span>
    </div>
</footer>

<script src="${ctx}/static/js/favorite.js?v=20261202" defer></script>
</body>
</html>
