<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>本周摄入 · 福工商干饭雷达</title>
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
            <a class="active" href="${ctx}/nutrition/today">营养</a>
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

<main class="container nutrition-page" data-ctx="${ctx}">
    <div class="list-head">
        <div>
            <p class="eyebrow">WEEKLY TREND</p>
            <h1>本周摄入</h1>
            <p class="muted">最近 7 天热量与蛋白质；没有记餐的日期按 0 显示，不代表没吃。</p>
        </div>
        <nav class="nutrition-tabs" aria-label="营养页面">
            <a href="${ctx}/nutrition/today">今日</a>
            <a class="active" href="${ctx}/nutrition/week">本周</a>
            <a href="${ctx}/nutrition/profile">身体档案</a>
        </nav>
    </div>

    <c:if test="${not profile.exists}">
        <div class="nutrition-banner">
            <span>设置身体档案后会显示目标线，趋势更容易看懂。</span>
            <a class="btn btn-primary btn-sm" href="${ctx}/nutrition/profile">去设置档案</a>
        </div>
    </c:if>

    <section class="nutrition-section">
        <div class="week-kpis">
            <div class="week-kpi">
                <span>7 天平均热量</span>
                <strong id="avgCalories">—</strong>
            </div>
            <div class="week-kpi">
                <span>7 天平均蛋白</span>
                <strong id="avgProtein">—</strong>
            </div>
            <div class="week-kpi">
                <span>每日目标</span>
                <strong id="weekTarget">—</strong>
            </div>
        </div>
        <div id="weekChart" class="week-chart" aria-label="近 7 天热量趋势"></div>
        <p id="weekHint" class="muted">正在加载趋势数据…</p>
    </section>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 饮食营养</span>
        <span>估算值，非医学建议</span>
    </div>
</footer>

<script src="${ctx}/static/vendor/echarts/5/echarts.min.js"></script>
<script src="${ctx}/static/js/nutrition.js?v=m12" defer></script>
</body>
</html>
