<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>个人中心 · 福工商干饭雷达</title>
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
            <a href="${ctx}/">首页</a>
            <a href="${ctx}/dishes">菜品</a>
            <a href="${ctx}/user/favorites">我的收藏</a>
            <a href="${ctx}/review/mine">我的评价</a>
            <a href="${ctx}/pick">摇一摇</a>
            <c:if test="${bottleEnabled}">
                <a href="${ctx}/bottle">漂流瓶</a>
            </c:if>
            <c:if test="${sessionScope.loginUser.role == 'ADMIN'}">
                <a href="${ctx}/admin/users">后台</a>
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

            <a class="notice-bell" href="${ctx}/user/center" data-ctx="${ctx}" aria-label="消息通知">
                通知<span class="notice-badge" data-notice-unread ${user.unreadNoticeCount > 0 ? '' : 'hidden'}>${user.unreadNoticeCount}</span>
            </a>
            <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
        </div>
    </div>
</header>

<main class="container section">
    <section class="profile-card">
        <div class="profile-head">
            <div class="avatar"><c:out value="${fn:substring(user.nickname, 0, 1)}"/></div>
            <div>
                <h1><c:out value="${user.nickname}"/></h1>
                <p>
                    <c:out value="${user.roleDesc}"/>
                    · 信用分 <c:out value="${user.credit}"/>
                    · 加入于 <c:out value="${user.createTime}"/>
                </p>
            </div>
        </div>
    </section>

    <%@ include file="../common/highlight-meal-calendar.jsp" %>

    <%@ include file="../common/highlight-wrapped.jsp" %>

    <section class="taste-card" aria-label="我的干饭画像">
        <div class="section-head">
            <div>
                <p class="eyebrow">TASTE PROFILE</p>
                <h2>我的干饭画像</h2>
            </div>
            <a class="btn btn-ghost btn-sm" href="${ctx}/profile/${user.id}">查看完整画像</a>
        </div>
        <c:choose>
            <c:when test="${taste.generating}">
                <div class="taste-generating">
                    <p>画像生成中：再记录 <strong>${taste.nextUnlock}</strong> 餐（评价、收藏、记餐、摇一摇都算）就能解锁人格与六维雷达。</p>
                    <div class="taste-actions">
                        <a class="btn btn-primary btn-sm" href="${ctx}/pick">去摇一摇</a>
                        <a class="btn btn-ghost btn-sm" href="${ctx}/dishes">去写评价</a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="taste-card-body">
                    <div class="taste-mini-radar" data-taste-radar
                         data-values="${taste.radarValues}"
                         data-labels="${taste.radarLabels}"></div>
                    <div class="taste-mini-info">
                        <span class="persona-badge"><c:out value="${taste.personaName}"/></span>
                        <p class="muted">${taste.confidenceDesc} · 基于 ${taste.dataCount} 条行为</p>
                        <p class="taste-persona-reason"><c:out value="${taste.personaReason}"/></p>
                        <div class="taste-tags">
                            <c:forEach items="${taste.funTags}" var="tag">
                                <span class="chip ${tag.main ? 'chip-brand' : ''}"><c:out value="${tag.name}"/></span>
                            </c:forEach>
                        </div>
                    </div>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="center-grid" aria-label="我的数据">
        <div class="center-card">
            <strong>${user.reviewCount}</strong>
            <span>条评价</span>
        </div>
        <div class="center-card">
            <strong>${user.favoriteCount}</strong>
            <span>个收藏</span>
        </div>
        <div class="center-card">
            <strong>${user.pickCount}</strong>
            <span>次食签</span>
        </div>
        <div class="center-card">
            <strong>${user.todayPick.streak}</strong>
            <span>天连续摇一摇</span>
        </div>
    </section>

    <section class="center-section" aria-label="我的收藏">
        <div class="section-head">
            <div>
                <h2>我的收藏</h2>
                <p>列表或详情页点“收藏”，想吃的菜就会出现在这里。</p>
            </div>
            <a class="btn btn-ghost btn-sm" href="${ctx}/user/favorites">查看全部</a>
        </div>
        <c:choose>
            <c:when test="${empty user.favorites}">
                <div class="empty-state">
                    <p>还没有收藏任何菜品。</p>
                    <p class="muted">看到想吃的，先收藏起来，下次直接来。</p>
                    <div class="detail-actions" style="justify-content:center">
                        <a class="btn btn-primary btn-sm" href="${ctx}/dishes">去逛菜品</a>
                    </div>
                </div>
            </c:when>
            <c:otherwise>
                <div class="dish-grid">
                    <c:forEach items="${user.favorites}" var="dish">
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
                                <c:if test="${dish.status == 2}">
                                    <span class="soldout">售罄</span>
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
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="center-section" aria-label="最近评价">
        <div class="section-head">
            <h2>最近评价</h2>
            <a class="btn btn-ghost btn-sm" href="${ctx}/review/mine">全部评价</a>
        </div>
        <c:choose>
            <c:when test="${empty user.recentReviews}">
                <div class="empty-state">
                    <p>还没有写过评价。</p>
                    <p class="muted">吃完顺手评一句，帮同学少踩一次雷。</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="review-list">
                    <c:forEach items="${user.recentReviews}" var="review">
                        <article class="review-item">
                            <div class="review-head">
                                <div>
                                    <a href="${ctx}/dish/${review.dishId}"><strong><c:out value="${review.dishName}"/></strong></a>
                                    <span class="review-time"><c:out value="${review.createTime}"/></span>
                                </div>
                                <div class="review-score" aria-label="总评 ${review.scoreOverall} 星">
                                    <span class="stars">
                                        <c:forEach begin="1" end="${review.scoreOverall}">★</c:forEach>
                                        <c:forEach begin="1" end="${5 - review.scoreOverall}"><span class="star-off">★</span></c:forEach>
                                    </span>
                                    <strong>${review.scoreOverall}.0</strong>
                                </div>
                            </div>
                            <c:if test="${not empty review.content}">
                                <p class="review-content"><c:out value="${review.content}"/></p>
                            </c:if>
                            <p class="review-sub">
                                <span class="chip"><c:out value="${review.auditStatusDesc}"/></span>
                                <c:if test="${not empty review.rejectReason}">
                                    · <c:out value="${review.rejectReason}"/>
                                </c:if>
                            </p>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="center-section" aria-label="今日食签">
        <div class="section-head">
            <h2>今日食签</h2>
            <a class="btn btn-ghost btn-sm" href="${ctx}/pick">去摇一摇</a>
        </div>
        <c:choose>
            <c:when test="${empty user.todayPick.items}">
                <div class="empty-state">
                    <p>今天还没有摇过。</p>
                    <p class="muted">选择困难的时候，让干饭雷达替你决定。</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="pick-sign-list">
                    <c:forEach items="${user.todayPick.items}" var="item">
                        <a class="pick-sign-card" href="${ctx}/dish/${item.dishId}">
                            <div class="pick-sign-head">
                                <span class="chip"><c:out value="${item.mealTypeDesc}"/></span>
                                <span class="review-time">${item.createTime}</span>
                            </div>
                            <h3><c:out value="${item.name}"/></h3>
                            <p class="dish-loc">
                                <c:out value="${item.canteenName}"/> · ${item.floorNo}F · <c:out value="${item.stallName}"/>
                            </p>
                            <p class="pick-sign-meta">
                                <span class="price">&yen;${item.price}</span>
                                <c:if test="${item.eaten == 1}">
                                    <span class="chip chip-ok">已吃过</span>
                                </c:if>
                            </p>
                        </a>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <section class="center-section" aria-label="消息通知">
        <div class="section-head">
            <h2>消息通知</h2>
            <c:if test="${user.unreadNoticeCount > 0}">
                <button class="btn btn-ghost btn-sm" type="button"
                        data-notice-read-all data-ctx="${ctx}">全部标为已读</button>
            </c:if>
        </div>
        <c:choose>
            <c:when test="${empty user.notices}">
                <div class="empty-state">
                    <p>还没有消息。</p>
                    <p class="muted">评价审核结果、档口回复和举报处理会出现在这里。</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="notice-center-list">
                    <c:forEach items="${user.notices}" var="notice">
                        <article class="notice-center-item ${notice.isRead == 1 ? '' : 'is-unread'}">
                            <div class="notice-center-head">
                                <span class="chip"><c:out value="${notice.typeDesc}"/></span>
                                <strong><c:out value="${notice.title}"/></strong>
                                <time class="muted"><c:out value="${notice.createTime}"/></time>
                            </div>
                            <p><c:out value="${notice.content}"/></p>
                            <c:if test="${notice.isRead == 0}">
                                <button class="btn btn-ghost btn-sm" type="button"
                                        data-notice-id="${notice.id}" data-ctx="${ctx}">标为已读</button>
                            </c:if>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 个人中心</span>
        <span>收藏、评价、食签一次看全</span>
    </div>
</footer>

<c:if test="${not taste.generating}">
    <script src="${ctx}/static/vendor/echarts/5/echarts.min.js"></script>
    <script src="${ctx}/static/js/taste-radar.js?v=m14" defer></script>
</c:if>
<script src="${ctx}/static/js/app.js?v=m10" defer></script>
<script src="${ctx}/static/js/highlight-calendar.js?v=20261210" defer></script>
<script src="${ctx}/static/js/highlight-wrapped.js?v=20261210" defer></script>
</body>
</html>
