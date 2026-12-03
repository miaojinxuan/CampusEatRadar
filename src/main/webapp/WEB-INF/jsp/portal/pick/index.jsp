<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>摇一摇 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=20261209">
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
            <a href="${ctx}/review/mine">我的评价</a>
            <a class="active" href="${ctx}/pick">摇一摇</a>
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

<main class="container pick-page" id="pickPage" data-ctx="${ctx}">

    <section class="pick-hero">
        <div>
            <p class="eyebrow">选择困难症救星</p>
            <h1>今天吃什么？</h1>
            <p class="muted">在你能接受的范围内，替你摇一个不后悔的决定。</p>
        </div>
        <div class="streak-badge">
            <span>连续</span>
            <strong id="streakNum">${streak}</strong>
            <span>天摇一摇</span>
        </div>
    </section>

    <section class="pick-filter-card">
        <div class="pick-filters">
            <label class="pick-field">
                <span>餐次</span>
                <select id="mealType" class="form-select">
                    <c:forEach items="${mealTypeOptions}" var="m">
                        <option value="${m.code}" <c:if test="${m.code == defaultMealType}">selected</c:if>>${m.desc}</option>
                    </c:forEach>
                </select>
            </label>
            <label class="pick-field">
                <span>食堂</span>
                <select id="canteenId" class="form-select">
                    <option value="">全部食堂</option>
                    <c:forEach items="${canteens}" var="c">
                        <option value="${c.id}"><c:out value="${c.name}"/></option>
                    </c:forEach>
                </select>
            </label>
            <label class="pick-field">
                <span>预算上限</span>
                <input id="maxPrice" class="form-input" type="number" min="0" step="1" placeholder="不限">
            </label>
            <label class="check-line pick-nospicy">
                <input id="noSpicy" type="checkbox"> 不要辣
            </label>
        </div>

        <button id="shakeBtn" class="shake-btn" type="button">
            <span class="shake-icon">摇</span>
            <span class="shake-text">摇一摇 / 帮我选</span>
        </button>
        <p class="form-help" id="pickHint">点击按钮，或在手机上直接摇一摇；iOS 会先询问动作权限。</p>
        <div id="pickError" class="alert alert-error" hidden></div>
        <c:if test="${highlightEnabled and highlightThreeCardsEnabled}">
            <div class="pick-alt-actions">
                <button id="threeCardsBtn" class="btn btn-ghost" type="button">给我三张卡</button>
            </div>
        </c:if>
    </section>

    <section id="pickResult" class="pick-result" hidden></section>

    <%@ include file="../common/highlight-three-cards.jsp" %>

    <p class="muted">没摇到想吃的？<a href="${ctx}/spots">逛逛校外宝藏</a>，或者 <a href="${ctx}/spot/submit">投稿一家</a>。</p>

    <section class="pick-today">
        <div class="section-head">
            <h2>今日食签</h2>
            <p>当天摇中的记录，按餐次归档；确认吃过会打上标记。</p>
        </div>
        <div class="today-grid" id="todayGrid">
            <c:forEach items="${mealTypeOptions}" var="m">
                <div class="today-slot" data-meal="${m.code}">
                    <span class="slot-label">${m.desc}</span>
                    <div class="slot-body">
                        <c:set var="slotHas" value="false"/>
                        <c:forEach items="${today.items}" var="item">
                            <c:if test="${item.mealType == m.code}">
                                <c:set var="slotHas" value="true"/>
                                <a class="slot-dish" href="${ctx}/dish/${item.dishId}">
                                    <span class="slot-name"><c:out value="${empty item.comboText ? item.name : item.comboText}"/></span>
                                    <span class="slot-meta">${item.createTime}<c:if test="${item.eaten == 1}"> · 已吃</c:if></span>
                                </a>
                            </c:if>
                        </c:forEach>
                        <c:if test="${not slotHas}">
                            <span class="slot-empty">待揭晓</span>
                        </c:if>
                    </div>
                </div>
            </c:forEach>
        </div>
    </section>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 每日 03:10 重算榜单</span>
        <span><a href="${ctx}/rank/rule">榜单口径</a></span>
    </div>
</footer>

<script src="${ctx}/static/js/pick.js?v=20261209" defer></script>
<script src="${ctx}/static/js/highlight-cards.js?v=20261210" defer></script>
</body>
</html>
