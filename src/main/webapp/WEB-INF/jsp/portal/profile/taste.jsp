<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${taste.nickname}"/> 的干饭画像 · 福工商干饭雷达</title>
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
            <a href="${ctx}/ranks">榜单</a>
            <a href="${ctx}/pick">摇一摇</a>
            <a href="${ctx}/nutrition/today">营养</a>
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

<main class="container taste-page">
    <div class="list-head">
        <div>
            <p class="eyebrow">TASTE PROFILE</p>
            <h1><c:out value="${taste.nickname}"/> 的干饭画像</h1>
            <p class="muted">由最近 180 天的评价、收藏、记餐、摇一摇和饭搭子自动生成，只做聚合展示，不构成健康建议。</p>
        </div>
        <c:if test="${taste.self}">
            <div class="taste-head-actions">
                <form method="post" action="${ctx}/user/taste/privacy">
                    <input type="hidden" name="hidden" value="${taste.hidden ? 0 : 1}">
                    <button class="btn btn-ghost btn-sm" type="submit">
                        ${taste.hidden ? '公开我的画像' : '隐藏我的画像'}
                    </button>
                </form>
                <a class="btn btn-ghost btn-sm" href="${ctx}/user/center">回个人中心</a>
            </div>
        </c:if>
    </div>

    <c:choose>
        <c:when test="${taste.hiddenView}">
            <section class="taste-empty">
                <h2>对方未公开画像</h2>
                <p class="muted">TA 选择只让自己看到干饭画像。去榜单和菜品页逛逛吧。</p>
                <a class="btn btn-primary btn-sm" href="${ctx}/dishes">去逛菜品</a>
            </section>
        </c:when>
        <c:when test="${taste.generating}">
            <section class="taste-empty">
                <p class="eyebrow">COLLECTING</p>
                <h2>画像生成中</h2>
                <p>再记录 <strong>${taste.nextUnlock}</strong> 餐（评价、收藏、记餐、摇一摇都算），就能解锁人格与六维雷达。</p>
                <p class="muted">当前已有 ${taste.dataCount} 条行为，样本不足时不会硬凹人格。</p>
                <div class="taste-actions">
                    <a class="btn btn-primary btn-sm" href="${ctx}/pick">去摇一摇</a>
                    <a class="btn btn-ghost btn-sm" href="${ctx}/dishes">去写评价</a>
                </div>
            </section>
        </c:when>
        <c:otherwise>
            <section class="taste-hero">
                <div class="taste-persona-card">
                    <p class="eyebrow">PERSONA</p>
                    <h2 class="taste-persona-name"><c:out value="${taste.personaName}"/></h2>
                    <p class="taste-persona-reason"><c:out value="${taste.personaReason}"/></p>
                    <div class="taste-tags">
                        <c:forEach items="${taste.funTags}" var="tag">
                            <span class="chip ${tag.main ? 'chip-brand' : ''}"><c:out value="${tag.name}"/></span>
                        </c:forEach>
                    </div>
                    <p class="taste-confidence">
                        <span class="chip"><c:out value="${taste.confidenceDesc}"/></span>
                        · 基于 ${taste.dataCount} 条行为
                    </p>
                    <c:if test="${not empty taste.topTags}">
                        <p class="taste-top-tags">
                            常吃标签：
                            <c:forEach items="${taste.topTags}" var="name" varStatus="st">
                                <c:if test="${st.index > 0}"> · </c:if><c:out value="${name}"/>
                            </c:forEach>
                        </p>
                    </c:if>
                    <p class="muted taste-computed">更新于 <c:out value="${taste.computedAt}"/></p>
                </div>
                <div class="taste-radar-card">
                    <div class="taste-radar" data-taste-radar
                         data-values="${taste.radarValues}"
                         data-labels="${taste.radarLabels}"></div>
                    <p class="muted">样本少于 20 条时会向 50 分收缩，避免“一顿饭就满格辣力”。</p>
                </div>
            </section>

            <section class="taste-section">
                <div class="section-head">
                    <h2>六维明细</h2>
                    <p>数值 0~100，均来自已有行为字段。</p>
                </div>
                <div class="taste-metrics">
                    <div class="taste-metric">
                        <span>辣度均值</span>
                        <strong><fmt:formatNumber value="${taste.spicyAvg}" maxFractionDigits="1" minFractionDigits="1"/></strong>
                        <small>0~3</small>
                    </div>
                    <div class="taste-metric">
                        <span>客单价</span>
                        <strong><fmt:formatNumber value="${taste.priceAvg}" maxFractionDigits="1" minFractionDigits="1"/></strong>
                        <small>元</small>
                    </div>
                    <div class="taste-metric">
                        <span>单次热量</span>
                        <strong>${taste.kcalAvg}</strong>
                        <small>kcal</small>
                    </div>
                    <div class="taste-metric">
                        <span>荤食占比</span>
                        <strong><fmt:formatNumber value="${taste.meatRatio * 100}" maxFractionDigits="0"/></strong>
                        <small>%</small>
                    </div>
                    <div class="taste-metric">
                        <span>夜宵占比</span>
                        <strong><fmt:formatNumber value="${taste.nightRatio * 100}" maxFractionDigits="0"/></strong>
                        <small>%</small>
                    </div>
                    <div class="taste-metric">
                        <span>尝鲜度</span>
                        <strong><fmt:formatNumber value="${taste.novelty * 100}" maxFractionDigits="0"/></strong>
                        <small>%</small>
                    </div>
                </div>
            </section>

            <section class="taste-section taste-two-col">
                <div>
                    <div class="section-head"><h2>常去食堂</h2></div>
                    <c:choose>
                        <c:when test="${empty taste.canteenTop}">
                            <p class="muted">还没有足够的食堂行为。</p>
                        </c:when>
                        <c:otherwise>
                            <ol class="taste-rank">
                                <c:forEach items="${taste.canteenTop}" var="name" varStatus="st">
                                    <li><span class="taste-rank-no">${st.index + 1}</span><c:out value="${name}"/></li>
                                </c:forEach>
                            </ol>
                        </c:otherwise>
                    </c:choose>
                </div>
                <div>
                    <div class="section-head"><h2>干饭时段</h2></div>
                    <div class="taste-meal-time">
                        <c:forEach items="${taste.mealTime}" var="item">
                            <span><c:out value="${item.key}"/> <strong>${item.value}</strong></span>
                        </c:forEach>
                    </div>
                </div>
            </section>

            <%@ include file="../common/highlight-taste-neighbors.jsp" %>
        </c:otherwise>
    </c:choose>

    <section class="taste-section">
        <div class="section-head">
            <h2>全校干饭人格</h2>
            <p>按已公开画像统计，Top5。</p>
        </div>
        <c:choose>
            <c:when test="${empty taste.distribution}">
                <p class="muted">还没有公开画像，等大家记几餐后就会出现。</p>
            </c:when>
            <c:otherwise>
                <div class="persona-bars">
                    <c:forEach items="${taste.distribution}" var="item">
                        <div class="persona-bar-row">
                            <span class="persona-bar-label"><c:out value="${item.name}"/></span>
                            <span class="persona-bar-track">
                                <span class="persona-bar-fill" style="width:${item.ratio}%"></span>
                            </span>
                            <span class="persona-bar-cnt">${item.cnt} 人 · ${item.ratio}%</span>
                        </div>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>

    <p class="taste-disclaimer muted">画像仅用于站内选餐参考，不构成健康建议；关闭后公开页与接口都不返回明细。</p>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 干饭画像</span>
        <span>真实统计，不做诱导分享</span>
    </div>
</footer>

<c:if test="${not taste.hiddenView and not taste.generating}">
    <script src="${ctx}/static/vendor/echarts/5/echarts.min.js"></script>
    <script src="${ctx}/static/js/taste-radar.js?v=m14" defer></script>
    <script src="${ctx}/static/js/highlight-neighbors.js?v=20261210" defer></script>
</c:if>
</body>
</html>
