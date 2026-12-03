<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=20261204">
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
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/user/favorites">我的收藏</a>
            </c:if>
            <a href="${ctx}/ranks">榜单</a>
            <a href="${ctx}/pick">摇一摇</a>
            <a href="${ctx}/spots">宝藏</a>
            <a href="${ctx}/buddy">饭搭子</a>
            <c:if test="${bottleEnabled}">
                <a href="${ctx}/bottle">漂流瓶</a>
            </c:if>
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/nutrition/today">营养</a>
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

            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <a class="notice-bell" href="${ctx}/user/center" data-ctx="${ctx}" aria-label="消息通知">
                        通知<span class="notice-badge" data-notice-unread hidden>0</span>
                    </a>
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

<main>
    <section class="container hero">
        <div>
            <p class="eyebrow">福工商 · 校园干饭指南</p>
            <h1>今天，<br>吃点好的。</h1>
            <p class="lead">把食堂档口、真实评价和摇一摇放在一起。不靠运气，也不靠广告。</p>
            <div class="hero-actions">
                <!-- M5 接入后改为 ${ctx}/pick -->
                <a class="btn btn-primary" href="${ctx}/pick">开始摇一摇</a>
                <a class="btn btn-ghost" href="${ctx}/dishes">逛菜品</a>
                <c:if test="${not empty sessionScope.loginUser}">
                    <a class="btn btn-ghost" href="${ctx}/nutrition/today">今日摄入</a>
                </c:if>
            </div>
            <p class="hero-note">菜品浏览与筛选已上线；摇一摇、评价、收藏按模块逐步接入。</p>
        </div>

        <article class="hero-card" id="pick">
            <c:choose>
                <c:when test="${not empty todayDish}">
                    <div class="dish-cover">
                        <span class="dish-tag">今日食签</span>
                        <span class="dish-name"><c:out value="${todayDish.name}"/></span>
                        <a class="btn btn-primary btn-sm hero-cover-cta"
                           href="${ctx}/dish/${todayDish.id}?from=home">查看详情</a>
                    </div>
                    <div class="hero-card-body">
                        <div class="meta-row">
                            <span><c:out value="${todayDish.canteenName}"/><c:if test="${not empty todayDish.floorNo}"> · ${todayDish.floorNo} 楼</c:if></span>
                            <span class="score">${empty todayDish.avgScore ? '暂无评分' : todayDish.avgScore}</span>
                        </div>
                        <p>${todayDish.price} 元 · 已有 ${todayDish.scoreCnt} 条评价</p>
                        <div class="chip-row">
                            <c:if test="${todayDish.spicyLevel > 0}">
                                <span class="chip"><c:out value="${todayDish.spicyDesc}"/></span>
                            </c:if>
                            <c:forEach items="${fn:split(todayDish.tags, ',')}" var="tag">
                                <c:if test="${not empty fn:trim(tag)}">
                                    <span class="chip"><c:out value="${fn:trim(tag)}"/></span>
                                </c:if>
                            </c:forEach>
                        </div>
                    </div>
                </c:when>
                <c:otherwise>
                    <div class="dish-cover">
                        <span class="dish-tag">今日食签</span>
                        <span class="dish-name">今天吃什么？</span>
                        <a class="btn btn-primary btn-sm hero-cover-cta" href="${ctx}/dishes">去逛菜品</a>
                    </div>
                    <div class="hero-card-body">
                        <p>今天还没有食签，去菜品里逛逛。</p>
                    </div>
                </c:otherwise>
            </c:choose>
        </article>
    </section>

    <div class="container">
        <%@ include file="common/highlight-food-pulse.jsp" %>
    </div>

    <c:if test="${not empty notices}">
        <section class="container notice-strip" aria-label="校园公告">
            <div class="section-head">
                <p class="eyebrow">CAMPUS NOTICE</p>
                <h2>校园公告</h2>
            </div>
            <ul class="notice-list">
                <c:forEach items="${notices}" var="notice">
                    <li>
                        <a class="notice-item" href="${ctx}/notice/${notice.id}"
                           aria-label="查看公告：${fn:escapeXml(notice.title)}">
                            <span class="chip"><c:out value="${notice.typeDesc}"/></span>
                            <strong><c:out value="${notice.title}"/></strong>
                            <span class="notice-text"><c:out value="${notice.content}"/></span>
                            <time class="muted"><c:out value="${notice.createTime}"/></time>
                        </a>
                    </li>
                </c:forEach>
            </ul>
        </section>
    </c:if>

    <section class="container stats" id="stats" aria-label="平台数据">
        <div class="stat">
            <div class="stat-main">
                <strong>${canteenCount}</strong>
                <span>个食堂，覆盖生活区</span>
            </div>
            <a class="btn btn-primary btn-sm" href="${ctx}/dishes">看菜品</a>
        </div>
        <div class="stat">
            <div class="stat-main">
                <strong>${stallCount}</strong>
                <span>个档口，按楼层整理</span>
            </div>
            <a class="btn btn-primary btn-sm" href="${ctx}/dishes">看档口</a>
        </div>
        <div class="stat">
            <div class="stat-main">
                <strong>${dishCount}</strong>
                <span>道菜，持续补充评价</span>
            </div>
            <a class="btn btn-primary btn-sm" href="${ctx}/ranks">看榜单</a>
        </div>
    </section>

    <section class="container section" id="gems" aria-label="校外宝藏">
        <div class="section-head">
            <p class="eyebrow">HIDDEN GEMS</p>
            <h2>校门口也有宝藏</h2>
            <p>食堂没收录的店，交给同学一起补。先搜索，再投稿，管理员审核后发布。</p>
        </div>
        <article class="feature">
            <div class="feature-icon">宝</div>
            <h3>学生投稿，审核后上线</h3>
            <p>后街炸鸡、南门芋圆、西门牛肉面，发现一家就补一家；重复投稿会被查重拦下。</p>
            <div class="hero-actions">
                <a class="btn btn-primary" href="${ctx}/spots">去逛校外宝藏</a>
                <a class="btn btn-ghost" href="${ctx}/spot/submit">投稿一家</a>
            </div>
        </article>
    </section>

    <section class="container section" id="buddy" aria-label="饭搭子">
        <div class="section-head">
            <p class="eyebrow">MEAL BUDDY</p>
            <h2>一个人吃，也可以找人一起</h2>
            <p>从菜品详情发起饭搭子，约同一道菜、同一个档口。只走站内信，不交换手机号。</p>
        </div>
        <article class="feature">
            <div class="feature-icon">搭</div>
            <h3>先看共同口味，再决定要不要拼桌</h3>
            <p>发布时选 3~5 个口味标签，列表会告诉你“你们都想吃麻辣香锅”，比盲约更靠谱。</p>
            <div class="hero-actions">
                <a class="btn btn-primary" href="${ctx}/buddy">去饭搭子</a>
                <a class="btn btn-ghost" href="${ctx}/buddy/new">发布饭搭子</a>
            </div>
        </article>
    </section>

    <section class="container section" id="why">
        <div class="section-head">
            <p class="eyebrow">WHY IT WORKS</p>
            <h2>不是另一个外卖列表</h2>
            <p>先解决“吃什么”，再解决“好不好吃”。</p>
        </div>
        <div class="feature-grid">
            <article class="feature">
                <div class="feature-icon">摇</div>
                <h3>摇一摇，别纠结</h3>
                <p>按口碑、价格和近期吃过做加权，不是纯随机，也不会天天推同一家。</p>
                <div class="feature-actions">
                    <a class="btn btn-primary btn-sm" href="${ctx}/pick">去摇一摇</a>
                </div>
            </article>
            <article class="feature">
                <div class="feature-icon">榜</div>
                <h3>榜单看口碑，不看广告</h3>
                <p>贝叶斯加权 + 时间衰减，新店有冷启动，老店也不能一直吃老本。</p>
                <div class="feature-actions">
                    <a class="btn btn-primary btn-sm" href="${ctx}/ranks">去看榜单</a>
                </div>
            </article>
            <article class="feature">
                <div class="feature-icon">评</div>
                <h3>评价能追、能改、能申诉</h3>
                <p>审核状态可见，删除可撤销，档口可回复。差评不是一锤子买卖。</p>
                <div class="feature-actions">
                    <a class="btn btn-primary btn-sm" href="${ctx}/review/mine">去我的评价</a>
                </div>
            </article>
        </div>
    </section>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 课程设计原型</span>
        <span>暖色美食 + 清新圆润 · 后台同一套视觉语言</span>
    </div>
</footer>

<script src="${ctx}/static/js/app.js?v=m10" defer></script>
<script src="${ctx}/static/js/highlight-pulse.js?v=20261211" defer></script>
</body>
</html>
