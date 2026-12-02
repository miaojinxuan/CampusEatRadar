<%-- 校外宝藏列表：公开页；支持分类/区域/关键词筛选与分页，所有用户数据用 c:out 转义。 --%>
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
    <title>校外宝藏 · 福工商干饭雷达</title>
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

<main class="container spot-page">
    <section class="spot-hero">
        <div>
            <p class="eyebrow">HIDDEN GEMS</p>
            <h1>校外宝藏</h1>
            <p class="lead">食堂没收录的店，交给同学一起补。发现一家就投稿一家。</p>
        </div>
        <a class="btn btn-primary" href="${ctx}/spot/submit">投稿一家</a>
    </section>

    <form class="spot-filter card" method="get" action="${ctx}/spots">
        <label class="pick-field">
            <span>分类</span>
            <select class="form-select" name="category">
                <option value="">全部</option>
                <c:forEach items="${categoryLabels}" var="label" varStatus="st">
                    <c:if test="${st.index > 0}">
                        <option value="${st.index}" ${category == st.index ? 'selected' : ''}>
                            <c:out value="${label}"/>
                        </option>
                    </c:if>
                </c:forEach>
            </select>
        </label>
        <label class="pick-field">
            <span>区域</span>
            <select class="form-select" name="areaType">
                <option value="">全部</option>
                <c:forEach items="${areaLabels}" var="label" varStatus="st">
                    <c:if test="${st.index > 0}">
                        <option value="${st.index}" ${areaType == st.index ? 'selected' : ''}>
                            <c:out value="${label}"/>
                        </option>
                    </c:if>
                </c:forEach>
            </select>
        </label>
        <label class="pick-field spot-keyword">
            <span>关键词</span>
            <input class="form-input" type="text" name="keyword" maxlength="40"
                   value="${fn:escapeXml(keyword)}" placeholder="店名 / 地址 / 地标">
        </label>
        <div class="spot-filter-actions">
            <button class="btn btn-primary btn-sm" type="submit">筛选</button>
            <a class="btn btn-ghost btn-sm" href="${ctx}/spots">重置</a>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty-state">
                <p>还没有符合条件的校外宝藏。</p>
                <p class="muted">换个关键词，或者成为第一个投稿的人。</p>
                <p><a class="btn btn-primary btn-sm" href="${ctx}/spot/submit">投稿一家</a></p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="spot-grid">
                <c:forEach items="${page.list}" var="spot">
                    <a class="spot-card" href="${ctx}/spots/${spot.id}">
                        <div class="spot-cover">
                            <c:choose>
                                <c:when test="${not empty spot.coverUrl}">
                                    <img src="${ctx}${fn:escapeXml(spot.coverUrl)}" alt="${fn:escapeXml(spot.name)}">
                                </c:when>
                                <c:otherwise>
                                    <span class="spot-cover-char">${fn:substring(spot.name, 0, 1)}</span>
                                </c:otherwise>
                            </c:choose>
                            <span class="spot-tag">学生投稿</span>
                        </div>
                        <div class="spot-body">
                            <div class="spot-title">
                                <h3><c:out value="${spot.name}"/></h3>
                                <c:if test="${not empty spot.priceAvg}">
                                    <span class="spot-price">¥<fmt:formatNumber value="${spot.priceAvg}" pattern="0.##"/></span>
                                </c:if>
                            </div>
                            <p class="muted spot-address">
                                <c:out value="${spot.address}"/>
                                <c:if test="${not empty spot.landmark}"> · <c:out value="${spot.landmark}"/></c:if>
                            </p>
                            <p class="spot-reason"><c:out value="${spot.reason}"/></p>
                            <div class="spot-meta">
                                <span class="chip"><c:out value="${spot.categoryDesc}"/></span>
                                <span class="chip"><c:out value="${spot.areaTypeDesc}"/></span>
                                <span>想去 <strong>${spot.wantCnt}</strong></span>
                                <span>吃过 <strong>${spot.beenCnt}</strong></span>
                            </div>
                        </div>
                    </a>
                </c:forEach>
            </div>

            <c:if test="${page.totalPages > 1}">
                <div class="pager">
                    <c:url var="prevUrl" value="/spots">
                        <c:param name="pageNum" value="${page.pageNum - 1}"/>
                        <c:if test="${not empty category}"><c:param name="category" value="${category}"/></c:if>
                        <c:if test="${not empty areaType}"><c:param name="areaType" value="${areaType}"/></c:if>
                        <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                    </c:url>
                    <c:url var="nextUrl" value="/spots">
                        <c:param name="pageNum" value="${page.pageNum + 1}"/>
                        <c:if test="${not empty category}"><c:param name="category" value="${category}"/></c:if>
                        <c:if test="${not empty areaType}"><c:param name="areaType" value="${areaType}"/></c:if>
                        <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                    </c:url>
                    <c:if test="${page.pageNum > 1}">
                        <a class="btn btn-ghost btn-sm" href="${prevUrl}">上一页</a>
                    </c:if>
                    <span class="muted">第 ${page.pageNum} / ${page.totalPages} 页 · 共 ${page.total} 家</span>
                    <c:if test="${page.pageNum < page.totalPages}">
                        <a class="btn btn-ghost btn-sm" href="${nextUrl}">下一页</a>
                    </c:if>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 校外宝藏</span>
        <span>学生投稿 + 管理员审核，重复投稿会被查重拦下</span>
    </div>
</footer>

<script src="${ctx}/static/js/app.js?v=m11" defer></script>
</body>
</html>
