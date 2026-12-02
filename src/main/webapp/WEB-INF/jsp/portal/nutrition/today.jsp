<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>今日摄入 · 福工商干饭雷达</title>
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
            <p class="eyebrow">DAILY INTAKE</p>
            <h1>今日摄入</h1>
            <p class="muted">按菜品营养估算，记一餐自动汇总；数值为估算值，非医学建议。</p>
        </div>
        <nav class="nutrition-tabs" aria-label="营养页面">
            <a class="active" href="${ctx}/nutrition/today">今日</a>
            <a href="${ctx}/nutrition/week">本周</a>
            <a href="${ctx}/nutrition/profile">身体档案</a>
        </nav>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>
    <div id="nutritionAlert" class="alert alert-error" hidden></div>

    <c:if test="${not profile.exists}">
        <div class="nutrition-banner">
            <span>还没有身体档案，暂时算不出每日目标。</span>
            <a class="btn btn-primary btn-sm" href="${ctx}/nutrition/profile">去设置档案</a>
        </div>
    </c:if>

    <section class="nutrition-hero">
        <div class="calorie-ring" style="--pct:${daily.percent}">
            <div class="calorie-ring-inner">
                <strong>${daily.consumedCalories}</strong>
                <span>千卡已摄入</span>
            </div>
        </div>
        <div class="nutrition-summary">
            <div class="nutrition-kpis">
                <div>
                    <span>目标</span>
                    <strong>${daily.hasProfile ? daily.targetCalories : '—'}</strong>
                </div>
                <div>
                    <span>剩余可吃</span>
                    <strong class="${daily.hasProfile and daily.remainingCalories < 0 ? 'over' : ''}">
                        ${daily.hasProfile ? daily.remainingCalories : '—'}
                    </strong>
                </div>
                <div>
                    <span>完成度</span>
                    <strong>${daily.hasProfile ? daily.percent : 0}%</strong>
                </div>
            </div>

            <div class="macro-list">
                <div class="macro-row">
                    <span class="macro-name">蛋白质</span>
                    <div class="macro-bar">
                        <span style="width:${daily.hasProfile and daily.targetProtein > 0
                                ? (daily.consumedProtein * 100 / daily.targetProtein) : 0}%"></span>
                    </div>
                    <span class="macro-value">${daily.consumedProtein} / ${daily.hasProfile ? daily.targetProtein : '—'} g</span>
                </div>
                <div class="macro-row">
                    <span class="macro-name">脂肪</span>
                    <div class="macro-bar">
                        <span style="width:${daily.hasProfile and daily.targetFat > 0
                                ? (daily.consumedFat * 100 / daily.targetFat) : 0}%"></span>
                    </div>
                    <span class="macro-value">${daily.consumedFat} / ${daily.hasProfile ? daily.targetFat : '—'} g</span>
                </div>
                <div class="macro-row">
                    <span class="macro-name">碳水</span>
                    <div class="macro-bar">
                        <span style="width:${daily.hasProfile and daily.targetCarbs > 0
                                ? (daily.consumedCarbs * 100 / daily.targetCarbs) : 0}%"></span>
                    </div>
                    <span class="macro-value">${daily.consumedCarbs} / ${daily.hasProfile ? daily.targetCarbs : '—'} g</span>
                </div>
            </div>
            <p class="muted nutrition-note">日期 ${daily.date} · 目标按 Mifflin-St Jeor 估算，误差约 ±10%。</p>
        </div>
    </section>

    <section class="nutrition-section">
        <div class="section-head">
            <h2>今天吃了什么</h2>
            <p>记录可以删除；营养按记餐当时的菜品数据快照。</p>
        </div>

        <div class="meal-grid">
            <c:forEach begin="1" end="4" var="meal">
                <article class="meal-card">
                    <header class="meal-head">
                        <h3>
                            <c:choose>
                                <c:when test="${meal == 1}">早餐</c:when>
                                <c:when test="${meal == 2}">午餐</c:when>
                                <c:when test="${meal == 3}">晚餐</c:when>
                                <c:otherwise>加餐</c:otherwise>
                            </c:choose>
                        </h3>
                    </header>
                    <div class="meal-body">
                        <c:set var="found" value="false"/>
                        <c:forEach items="${daily.meals}" var="item">
                            <c:if test="${item.mealType == meal}">
                                <c:set var="found" value="true"/>
                                <div class="meal-item">
                                    <div class="meal-item-main">
                                        <c:choose>
                                            <c:when test="${not empty item.dishId}">
                                                <a href="${ctx}/dish/${item.dishId}"><c:out value="${item.nameSnapshot}"/></a>
                                            </c:when>
                                            <c:otherwise><c:out value="${item.nameSnapshot}"/></c:otherwise>
                                        </c:choose>
                                        <span class="muted">${item.servings} 份 · ${item.caloriesKcal} 千卡</span>
                                    </div>
                                    <div class="meal-item-meta">
                                        蛋白 ${item.proteinG}g · 脂肪 ${item.fatG}g · 碳水 ${item.carbsG}g
                                    </div>
                                    <button class="meal-delete" type="button" data-log-delete="${item.id}"
                                            aria-label="删除这条记录">删除</button>
                                </div>
                            </c:if>
                        </c:forEach>
                        <c:if test="${not found}">
                            <p class="meal-empty">还没有记录</p>
                        </c:if>
                    </div>
                </article>
            </c:forEach>
        </div>
    </section>

    <section class="nutrition-section">
        <div class="section-head">
            <h2>常吃 / 最近</h2>
            <p>来自你记过的菜，点一下按当前时间自动归到对应餐次。</p>
        </div>
        <c:choose>
            <c:when test="${empty daily.quick}">
                <div class="empty-state">
                    <p>还没有常吃记录。</p>
                    <p class="muted">去菜品详情或摇一摇结果里点「记一餐」，这里会自动出现。</p>
                    <a class="btn btn-primary btn-sm" href="${ctx}/dishes">去逛菜品</a>
                </div>
            </c:when>
            <c:otherwise>
                <div class="quick-grid">
                    <c:forEach items="${daily.quick}" var="q">
                        <article class="quick-card">
                            <a class="quick-main" href="${ctx}/dish/${q.dishId}">
                                <span class="quick-thumb">
                                    <c:choose>
                                        <c:when test="${not empty q.imageUrl}">
                                            <img src="${ctx}${q.imageUrl}" alt="">
                                        </c:when>
                                        <c:otherwise>${fn:substring(q.name, 0, 1)}</c:otherwise>
                                    </c:choose>
                                </span>
                                <span>
                                    <strong><c:out value="${q.name}"/></strong>
                                    <span class="muted">记过 ${q.times} 次 · 最近 ${q.lastDate}</span>
                                </span>
                            </a>
                            <div class="quick-actions">
                                <button class="btn btn-primary btn-sm" type="button"
                                        data-quick-add="${q.dishId}" data-servings="1">记一份</button>
                                <button class="btn btn-ghost btn-sm" type="button"
                                        data-quick-add="${q.dishId}" data-servings="0.5">半份</button>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 饮食营养</span>
        <span>估算值，非医学建议</span>
    </div>
</footer>

<script src="${ctx}/static/js/nutrition.js?v=m12" defer></script>
</body>
</html>
