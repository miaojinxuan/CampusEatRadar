<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>榜单规则 · 福工商干饭雷达</title>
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
            <a class="active" href="${ctx}/ranks">榜单</a>
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/review/mine">我的评价</a>
            </c:if>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/ranks">回到榜单</a>
        </div>
    </div>
</header>

<main class="container rank-page">
    <a class="back-link" href="${ctx}/ranks">&larr; 返回榜单</a>

    <div class="list-head">
        <div>
            <p class="eyebrow">透明口径</p>
            <h1>榜单规则</h1>
            <p class="muted">只统计审核通过且未删除的有效评价；待审、驳回、折叠的评价不计分。</p>
        </div>
    </div>

    <section class="review-card rule-card">
        <h2>三个榜怎么排</h2>
        <div class="rule-grid">
            <div class="rule-item">
                <h3>口碑榜</h3>
                <p>按口碑分（贝叶斯加权分）从高到低；有效评价数达到 ${minReviews} 条才入榜。</p>
                <p class="muted">分数越高越靠前，同分看评价数。</p>
            </div>
            <div class="rule-item">
                <h3>热度榜</h3>
                <p>按近 7 天被摇中次数从高到低；近 7 天没被摇中的菜品不入榜。</p>
                <p class="muted">同次数看评价数，再看上新时间。</p>
            </div>
            <div class="rule-item">
                <h3>性价比榜</h3>
                <p>按「均分 ÷ 价格」从高到低；有效评价数达到 ${minReviews} 条、价格大于 0 才入榜。</p>
                <p class="muted">贵不贵和好不好吃一起看。</p>
            </div>
        </div>
    </section>

    <section class="review-card rule-card">
        <h2>口碑分怎么算</h2>
        <p class="rule-formula">
            score = (v / (v + m)) × R + (m / (v + m)) × C
        </p>
        <ul class="rule-list">
            <li><strong>v</strong>：时间衰减后的有效评价数。每条评价权重 = 0.5^(天数 / ${halfLifeDays})，越久越轻。</li>
            <li><strong>R</strong>：按权重加权的平均分。</li>
            <li><strong>C</strong>：同餐次所有有效评价的均分，作为基准分；没有数据时取 ${priorScore}。</li>
            <li><strong>m</strong>：先验样本量，当前为 ${priorWeight}。m 越大，越不相信少量高分。</li>
        </ul>
        <p class="muted">
            这样 1 条 5 星不会打过 180 条 4.6 星；半年前的 5 星权重也低于昨天的 4 星。
        </p>
    </section>

    <section class="review-card rule-card">
        <h2>什么时候更新</h2>
        <ul class="rule-list">
            <li>单条评价审核通过、删除、撤销删除：立即重算该菜品分数，榜单 5 秒内可见变化。</li>
            <li>每日 03:10 全站重算一次，修正历史数据与时间衰减。</li>
            <li>菜品下架、删除、评价折叠后不再出现在榜单。</li>
        </ul>
    </section>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达</span>
        <span><a href="${ctx}/ranks">回到榜单</a></span>
    </div>
</footer>

</body>
</html>
