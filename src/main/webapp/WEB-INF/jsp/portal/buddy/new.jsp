<%-- 发布饭搭子：可关联菜品，标签 3~5 个，提交后进入待审；所有文本输出走 c:out。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>发布饭搭子 · 福工商干饭雷达</title>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/buddy">返回列表</a>
        </div>
    </div>
</header>

<main class="container buddy-page">
    <section class="buddy-hero">
        <div>
            <p class="eyebrow">NEW MEAL BUDDY</p>
            <h1>发布饭搭子</h1>
            <p class="lead">写清楚吃什么、几点、在哪层。提交后会在后台审核，通过后展示。</p>
        </div>
    </section>

    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <c:if test="${not empty dish}">
        <div class="card buddy-dish-banner">
            <span class="muted">一起吃什么</span>
            <strong><c:out value="${dish.name}"/></strong>
            <span class="muted">
                <c:out value="${dish.canteenName}"/> · ${dish.floorNo}F · <c:out value="${dish.stallName}"/>
                · &yen;${dish.price}
            </span>
            <a class="btn btn-ghost btn-sm" href="${ctx}/dish/${dish.id}">看菜品</a>
        </div>
    </c:if>

    <form class="card buddy-form" method="post" action="${ctx}/buddy/save" data-buddy-form>
        <c:if test="${not empty form.dishId}">
            <input type="hidden" name="dishId" value="${form.dishId}">
        </c:if>
        <div class="form-row">
            <div class="form-group">
                <label class="form-label" for="title">标题</label>
                <input class="form-input" id="title" name="title" type="text" maxlength="40" required
                       placeholder="例如：中午一起吃麻辣香锅" value="${fn:escapeXml(form.title)}">
            </div>
            <div class="form-group">
                <label class="form-label" for="activityType">活动类型</label>
                <select class="form-select" id="activityType" name="activityType">
                    <c:forEach items="${activityLabels}" var="label" varStatus="st">
                        <c:if test="${st.index > 0}">
                            <option value="${st.index}" ${form.activityType == st.index ? 'selected' : ''}>
                                <c:out value="${label}"/>
                            </option>
                        </c:if>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="form-group">
            <label class="form-label" for="content">想怎么吃</label>
            <textarea class="form-textarea" id="content" name="content" rows="4" maxlength="500" required
                      placeholder="写清楚几楼、几点、AA 还是各付各的、口味要求。不要填写手机号/微信。"><c:out value="${form.content}"/></textarea>
            <p class="form-hint">联系方式请只用站内信，不要填写手机号、微信号。</p>
        </div>

        <div class="form-row form-row-3">
            <div class="form-group">
                <label class="form-label" for="location">地点</label>
                <input class="form-input" id="location" name="location" type="text" maxlength="40" required
                       placeholder="二食堂四楼 / 一食堂一楼 / 东门" value="${fn:escapeXml(form.location)}">
            </div>
            <div class="form-group">
                <label class="form-label" for="startTime">开始时间</label>
                <input class="form-input" id="startTime" name="startTime" type="datetime-local" required
                       value="${fn:escapeXml(form.startTime)}">
            </div>
            <div class="form-group">
                <label class="form-label" for="maxMembers">人数上限</label>
                <input class="form-input" id="maxMembers" name="maxMembers" type="number"
                       min="2" max="10" value="${empty form.maxMembers ? 4 : form.maxMembers}">
            </div>
        </div>

        <div class="form-group">
            <label class="form-label">标签（选 3~5 个）</label>
            <p class="form-hint">标签会用于匹配和筛选。找不到合适的？可以在下方申请新标签。</p>

            <c:forEach items="${tagGroups}" var="group">
                <p class="tag-group-title"><c:out value="${group.value[0].scopeDesc}"/></p>
                <c:forEach items="${group.value}" var="tag">
                    <label class="tag-check">
                        <input type="checkbox" name="tagIds" value="${tag.id}" data-tag-check
                               ${form.hasTag(tag.id) ? 'checked' : ''}>
                        <span>#<c:out value="${tag.name}"/></span>
                    </label>
                </c:forEach>
            </c:forEach>
            <p class="form-hint" data-tag-count>已选 0 个，需 3~5 个</p>
        </div>

        <div class="form-actions-row">
            <button class="btn btn-primary" type="submit" data-buddy-submit>提交审核</button>
            <a class="btn btn-ghost" href="${ctx}/buddy">取消</a>
        </div>
    </form>

    <section class="card buddy-tag-apply">
        <h2 class="card-title">申请新标签</h2>
        <p class="muted">提交后进入待审，管理员通过后可用于菜品标签、评价标签和饭搭子匹配。</p>
        <form data-tag-apply-form action="${ctx}/api/tag/apply" method="post" class="form-row form-row-3">
            <div class="form-group">
                <label class="form-label" for="tagName">标签名</label>
                <input class="form-input" id="tagName" name="name" maxlength="10" required>
            </div>
            <div class="form-group">
                <label class="form-label" for="tagScope">分类</label>
                <select class="form-select" id="tagScope" name="scope">
                    <option value="1">兴趣</option>
                    <option value="2">口味</option>
                    <option value="3">场景</option>
                    <option value="4" selected>通用</option>
                </select>
            </div>
            <div class="form-group tag-apply-action">
                <button class="btn btn-ghost btn-sm" type="submit">提交申请</button>
            </div>
        </form>
        <p class="form-hint" data-tag-apply-msg></p>
    </section>
</main>

<script src="${ctx}/static/js/buddy.js"></script>
</body>
</html>
