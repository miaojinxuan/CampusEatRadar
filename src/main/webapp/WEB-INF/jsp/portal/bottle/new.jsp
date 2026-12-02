<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>投一个漂流瓶 · 福工商干饭雷达</title>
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
            <a href="${ctx}/buddy">饭搭子</a>
            <a class="active" href="${ctx}/bottle">漂流瓶</a>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/bottle">返回漂流瓶</a>
        </div>
    </div>
</header>

<main class="container bottle-page bottle-form-page">
    <div class="list-head">
        <div>
            <p class="eyebrow">THROW A BOTTLE</p>
            <h1>投一个漂流瓶</h1>
            <p class="muted">最多 80 字；审核通过后开始漂流 7 天。请勿填写手机号、微信等联系方式。</p>
        </div>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <form class="card bottle-form" method="post" action="${ctx}/bottle" id="bottleForm">
        <label class="pick-field">
            <span>瓶子类型</span>
            <select class="form-select" name="type" required>
                <option value="1" ${form.type == 1 ? 'selected' : ''}>找饭搭子</option>
                <option value="2" ${form.type == 2 ? 'selected' : ''}>推荐一道菜</option>
                <option value="3" ${form.type == 3 ? 'selected' : ''}>许愿想吃</option>
            </select>
        </label>

        <label class="pick-field">
            <span>瓶子里的话</span>
            <textarea class="form-input" name="content" id="bottleContent" rows="4" maxlength="80"
                      placeholder="例如：周五中午想去二食堂吃麻辣香锅，有人一起拼桌吗？" required><c:out value="${form.content}"/></textarea>
            <small class="muted"><span id="bottleCount">0</span>/80 字</small>
        </label>

        <label class="pick-field">
            <span>关联菜品（可选）</span>
            <select class="form-select" name="dishId">
                <option value="">不关联</option>
                <c:forEach items="${dishes}" var="dish">
                    <option value="${dish.id}" ${form.dishId == dish.id ? 'selected' : ''}>
                        <c:out value="${dish.name}"/> · <c:out value="${dish.canteenName}"/>
                    </option>
                </c:forEach>
            </select>
        </label>

        <div class="pick-field">
            <span>标签（最多 3 个）</span>
            <div class="bottle-tag-picker">
                <c:forEach items="${tags}" var="tag">
                    <label class="chip chip-check">
                        <input type="checkbox" name="tagIds" value="${tag.id}"
                               data-bottle-tag ${form.tagIds != null && form.tagIds.contains(tag.id) ? 'checked' : ''}>
                        <c:out value="${tag.name}"/>
                    </label>
                </c:forEach>
            </div>
        </div>

        <div class="bottle-form-actions">
            <button class="btn btn-primary" type="submit">投进海里</button>
            <a class="btn btn-ghost" href="${ctx}/bottle">取消</a>
        </div>
    </form>
</main>

<script src="${ctx}/static/js/bottle.js?v=m15" defer></script>
</body>
</html>
