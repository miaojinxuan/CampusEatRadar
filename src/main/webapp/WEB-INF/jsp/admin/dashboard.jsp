<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261213">
    <link rel="stylesheet" href="${ctx}/static/css/highlight.css?v=20261212">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="dashboard"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>Dashboard</h1>
                <p class="muted">待审 ${dashboard.pendingReview} · 举报 ${dashboard.pendingReport} · 申诉 ${dashboard.pendingAppeal} · 宝藏 ${dashboard.pendingSpot}</p>
            </div>
            <div class="admin-topbar-actions">
                <a class="btn btn-ghost btn-sm" href="${ctx}/">查看前台</a>
                <span class="muted"><c:out value="${sessionScope.loginUser.nickname}"/></span>
                <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
            </div>
        </div>

        <c:if test="${not empty message}">
            <div class="alert alert-success"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <section class="admin-kpi-grid" aria-label="关键指标">
            <a class="admin-kpi" href="${ctx}/admin/reviews">
                <span>待审评价</span>
                <strong>${dashboard.pendingReview}</strong>
                <c:if test="${dashboard.pendingReview > 0}">
                    <span class="kpi-dot" aria-label="有待审">红点待处理</span>
                </c:if>
            </a>
            <a class="admin-kpi" href="${ctx}/admin/reports">
                <span>待处理举报</span>
                <strong>${dashboard.pendingReport}</strong>
            </a>
            <a class="admin-kpi" href="${ctx}/admin/reports?tab=appeal">
                <span>待处理申诉</span>
                <strong>${dashboard.pendingAppeal}</strong>
            </a>
            <a class="admin-kpi" href="${ctx}/admin/spots?status=0">
                <span>待审宝藏</span>
                <strong>${dashboard.pendingSpot}</strong>
            </a>
            <div class="admin-kpi">
                <span>今日食签</span>
                <strong>${dashboard.todayPicks}</strong>
            </div>
        </section>

        <section class="admin-card admin-quick-card">
            <div class="admin-card-head">
                <h2>快捷入口</h2>
            </div>
            <div class="admin-quick">
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/reviews">评价审核</a>
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/reports">举报处理</a>
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/reports?tab=appeal">申诉处理</a>
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/dishes">菜品管理</a>
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/users">用户管理</a>
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/notices">公告管理</a>
                <button class="btn btn-primary btn-sm" type="button" id="exportAllBtn"
                        data-export-url="/admin/export/dish">导出全量菜品</button>
            </div>
        </section>

        <c:set var="wishScope" value="admin"/>
        <%@ include file="../portal/common/highlight-wish-board.jsp" %>

        <div id="dashboardCharts" data-ctx="${ctx}" data-dish-id="${topDishes[0].dishId}">
            <section class="admin-chart-grid" aria-label="统计图表">
                <div class="admin-card chart-box">
                    <div id="chartCanteenAvg" class="chart-canvas"></div>
                </div>
                <div class="admin-card chart-box">
                    <div id="chartTrend" class="chart-canvas"></div>
                </div>
                <div class="admin-card chart-box">
                    <div id="chartPickTop" class="chart-canvas"></div>
                </div>
                <div class="admin-card chart-box">
                    <div class="chart-head">
                        <label for="scoreDistDish" class="muted">评分分布菜品</label>
                        <select id="scoreDistDish" class="field field-sm">
                            <c:forEach items="${topDishes}" var="dish">
                                <option value="${dish.dishId}"><c:out value="${dish.name}"/></option>
                            </c:forEach>
                        </select>
                    </div>
                    <div id="chartScoreDist" class="chart-canvas"></div>
                </div>
            </section>
        </div>

        <section class="admin-card admin-log-card">
            <div class="admin-card-head">
                <h2>最近操作</h2>
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/dashboard">刷新</a>
            </div>
            <c:choose>
                <c:when test="${empty recentLogs}">
                    <p class="muted">暂无后台操作记录。</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>时间</th>
                                <th>操作人</th>
                                <th>模块</th>
                                <th>动作</th>
                                <th>详情</th>
                                <th>IP</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${recentLogs}" var="log">
                                <tr>
                                    <td><c:out value="${log.createTimeText}"/></td>
                                    <td><c:out value="${log.operatorName}"/></td>
                                    <td><c:out value="${log.module}"/></td>
                                    <td><c:out value="${log.action}"/></td>
                                    <td class="log-detail"><c:out value="${log.detail}"/></td>
                                    <td><c:out value="${log.ip}"/></td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
</div>

<script src="${ctx}/static/js/highlight-wish.js?v=20261210" defer></script>
<script src="${ctx}/static/vendor/echarts/5/echarts.min.js" defer></script>
<script src="${ctx}/static/js/admin.js" defer></script>
</body>
</html>
