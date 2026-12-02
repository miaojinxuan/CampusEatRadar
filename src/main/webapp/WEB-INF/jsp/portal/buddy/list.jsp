<%-- 饭搭子列表：公开页；标签/活动类型/关键词筛选，按匹配分排序。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>饭搭子 · 福工商干饭雷达</title>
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
            <a class="active" href="${ctx}/buddy">饭搭子</a>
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

<main class="container buddy-page">
    <section class="buddy-hero">
        <div>
            <p class="eyebrow">MEAL BUDDY</p>
            <h1>饭搭子</h1>
            <p class="lead">一个人点不了几个菜？找同学一起吃同一道菜。按共同口味标签匹配，联系方式只在站内信里聊。</p>
        </div>
        <div class="buddy-hero-actions">
            <a class="btn btn-primary" href="${ctx}/buddy/new">发布饭搭子</a>
            <a class="btn btn-ghost" href="${ctx}/buddy/mine">我的饭搭子</a>
        </div>
    </section>

    <c:if test="${not empty hotTags}">
        <section class="buddy-hot" aria-label="热门标签">
            <span class="buddy-hot-label">热门</span>
            <c:forEach items="${hotTags}" var="tag">
                <a class="chip ${tagId == tag.id ? 'chip-active' : ''}"
                   href="${ctx}/buddy?tagId=${tag.id}">
                    #<c:out value="${tag.name}"/>
                </a>
            </c:forEach>
        </section>
    </c:if>

    <form class="spot-filter card" method="get" action="${ctx}/buddy">
        <label class="pick-field">
            <span>活动</span>
            <select class="form-select" name="activityType">
                <option value="">全部</option>
                <c:forEach items="${activityLabels}" var="label" varStatus="st">
                    <c:if test="${st.index > 0}">
                        <option value="${st.index}" ${activityType == st.index ? 'selected' : ''}>
                            <c:out value="${label}"/>
                        </option>
                    </c:if>
                </c:forEach>
            </select>
        </label>
        <label class="pick-field">
            <span>标签</span>
            <select class="form-select" name="tagId">
                <option value="">全部</option>
                <c:forEach items="${allTags}" var="tag">
                    <option value="${tag.id}" ${tagId == tag.id ? 'selected' : ''}>
                        <c:out value="${tag.scopeDesc} · ${tag.name}"/>
                    </option>
                </c:forEach>
            </select>
        </label>
        <label class="pick-field spot-keyword">
            <span>关键词</span>
            <input class="form-input" type="text" name="keyword" maxlength="20"
                   value="${fn:escapeXml(keyword)}" placeholder="标题 / 地点 / 菜名">
        </label>
        <div class="spot-filter-actions">
            <button class="btn btn-primary btn-sm" type="submit">筛选</button>
            <a class="btn btn-ghost btn-sm" href="${ctx}/buddy">重置</a>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty-state">
                <p>还没有符合条件的饭搭子。</p>
                <p class="muted">换个标签，或者从菜品详情发起第一个。</p>
                <p><a class="btn btn-primary btn-sm" href="${ctx}/buddy/new">发布饭搭子</a></p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="buddy-grid">
                <c:forEach items="${page.list}" var="post">
                    <a class="buddy-card" href="${ctx}/buddy/${post.id}">
                        <div class="buddy-card-head">
                            <span class="buddy-badge buddy-badge-${post.activityType}">
                                <c:out value="${post.activityDesc}"/>
                            </span>
                            <span class="buddy-meta"><c:out value="${post.startTimeShort}"/></span>
                        </div>
                        <h3 class="buddy-title"><c:out value="${post.title}"/></h3>
                        <p class="buddy-excerpt"><c:out value="${post.content}"/></p>
                        <c:if test="${not empty post.dishName}">
                            <p class="buddy-dish-line">
                                一起吃：<strong><c:out value="${post.dishName}"/></strong>
                                <span class="muted">
                                    <c:out value="${post.canteenName}"/> · <c:out value="${post.stallName}"/>
                                </span>
                            </p>
                        </c:if>
                        <div class="chip-row">
                            <c:forEach items="${post.tags}" var="tag">
                                <span class="chip">#<c:out value="${tag.name}"/></span>
                            </c:forEach>
                        </div>
                        <c:if test="${not empty post.commonTags}">
                            <p class="buddy-common">
                                你们都喜欢：
                                <c:forEach items="${post.commonTags}" var="name" varStatus="st">
                                    <c:out value="${name}"/>${st.last ? '' : '、'}
                                </c:forEach>
                            </p>
                        </c:if>
                        <div class="buddy-card-foot">
                            <span><c:out value="${post.authorName}"/>
                                · 信用 ${post.authorCredit}</span>
                            <span>${post.joinedCount}/${post.maxMembers} 人</span>
                        </div>
                    </a>
                </c:forEach>
            </div>

            <c:if test="${page.totalPages > 1}">
                <nav class="pager" aria-label="分页">
                    <c:url var="prevUrl" value="/buddy">
                        <c:param name="pageNum" value="${page.pageNum - 1}"/>
                        <c:param name="tagId" value="${tagId}"/>
                        <c:param name="activityType" value="${activityType}"/>
                        <c:param name="keyword" value="${keyword}"/>
                    </c:url>
                    <c:url var="nextUrl" value="/buddy">
                        <c:param name="pageNum" value="${page.pageNum + 1}"/>
                        <c:param name="tagId" value="${tagId}"/>
                        <c:param name="activityType" value="${activityType}"/>
                        <c:param name="keyword" value="${keyword}"/>
                    </c:url>
                    <c:if test="${page.pageNum > 1}">
                        <a class="btn btn-ghost btn-sm" href="${prevUrl}">上一页</a>
                    </c:if>
                    <span class="muted">第 ${page.pageNum} / ${page.totalPages} 页，共 ${page.total} 条</span>
                    <c:if test="${page.pageNum < page.totalPages}">
                        <a class="btn btn-ghost btn-sm" href="${nextUrl}">下一页</a>
                    </c:if>
                </nav>
            </c:if>
        </c:otherwise>
    </c:choose>
</main>

<script src="${ctx}/static/js/app.js"></script>
</body>
</html>
