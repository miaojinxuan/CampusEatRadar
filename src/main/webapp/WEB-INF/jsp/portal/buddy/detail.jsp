<%-- 饭搭子详情：公开可见（非招募中仅作者/管理员）；作者审批申请，参与者互发站内信。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${post.title}"/> · 饭搭子</title>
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
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>

<main class="container buddy-page" data-buddy-detail data-ctx="${ctx}" data-post-id="${post.id}">
    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <article class="card buddy-detail">
        <div class="buddy-card-head">
            <span class="buddy-badge buddy-badge-${post.activityType}">
                <c:out value="${post.activityDesc}"/>
            </span>
            <span class="buddy-status">${post.statusDesc}</span>
        </div>
        <h1 class="buddy-detail-title"><c:out value="${post.title}"/></h1>

        <div class="buddy-meta-row">
            <span>发起人：<c:out value="${post.authorName}"/>（信用 ${post.authorCredit}）</span>
            <span>时间：<c:out value="${post.startTimeText}"/></span>
            <span>地点：<c:out value="${post.location}"/></span>
            <span>人数：${post.joinedCount}/${post.maxMembers}</span>
        </div>

        <c:if test="${not empty post.dishName}">
            <p class="buddy-dish-line">
                一起想吃：
                <a href="${ctx}/dish/${post.dishId}"><strong><c:out value="${post.dishName}"/></strong></a>
                <span class="muted">
                    <c:out value="${post.canteenName}"/> · <c:out value="${post.stallName}"/>
                </span>
                <c:if test="${post.matchScore > 0}">
                    <span class="chip">匹配分 ${post.matchScore}</span>
                </c:if>
            </p>
        </c:if>

        <div class="chip-row">
            <c:forEach items="${post.tags}" var="tag">
                <a class="chip" href="${ctx}/buddy?tagId=${tag.id}">#<c:out value="${tag.name}"/></a>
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

        <div class="buddy-content"><c:out value="${post.content}"/></div>

        <div class="form-actions-row">
            <c:choose>
                <c:when test="${post.owner}">
                    <c:if test="${post.status == 1 or post.status == 2}">
                        <form method="post" action="${ctx}/buddy/${post.id}/close">
                            <button class="btn btn-ghost btn-sm" type="submit">关闭招募</button>
                        </form>
                    </c:if>
                    <a class="btn btn-ghost btn-sm" href="${ctx}/buddy/mine">我的饭搭子</a>
                </c:when>
                <c:when test="${empty sessionScope.loginUser}">
                    <a class="btn btn-primary" href="${ctx}/login">登录后申请</a>
                </c:when>
                <c:when test="${post.canApply}">
                    <form class="buddy-apply-form" data-apply-form>
                        <input class="form-input" name="message" maxlength="200"
                               placeholder="简单介绍自己，例如：我也想吃这道菜，中午有空。">
                        <button class="btn btn-primary btn-sm" type="submit">申请加入</button>
                    </form>
                </c:when>
                <c:otherwise>
                    <span class="muted">
                        <c:choose>
                            <c:when test="${not empty post.myApplyStatus}">
                                你的申请状态：${post.myApplyStatus == 0 ? '待处理' :
                                    post.myApplyStatus == 1 ? '已通过' :
                                    post.myApplyStatus == 2 ? '已拒绝' : '已取消'}
                            </c:when>
                            <c:otherwise>当前不可申请</c:otherwise>
                        </c:choose>
                    </span>
                </c:otherwise>
            </c:choose>
        </div>
    </article>

    <c:if test="${post.owner and not empty applies}">
        <section class="card">
            <h2 class="card-title">申请列表</h2>
            <ul class="buddy-apply-list">
                <c:forEach items="${applies}" var="apply">
                    <li>
                        <div>
                            <strong><c:out value="${apply.userName}"/></strong>
                            <span class="muted"><c:out value="${apply.createTimeText}"/></span>
                            <p><c:out value="${apply.message}"/></p>
                        </div>
                        <div class="buddy-apply-actions">
                            <c:choose>
                                <c:when test="${apply.status == 0}">
                                    <button class="btn btn-primary btn-sm" type="button"
                                            data-apply-audit data-apply-id="${apply.id}" data-approve="true">通过</button>
                                    <button class="btn btn-ghost btn-sm" type="button"
                                            data-apply-audit data-apply-id="${apply.id}" data-approve="false">拒绝</button>
                                </c:when>
                                <c:otherwise>
                                    <span class="buddy-status">${apply.statusDesc}</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </li>
                </c:forEach>
            </ul>
        </section>
    </c:if>

    <c:if test="${post.canMessage}">
        <section class="card buddy-chat">
            <h2 class="card-title">站内信</h2>
            <p class="form-hint">只在这里沟通，不要交换手机号/微信。消息会同步到对方通知中心。</p>
            <div class="buddy-messages">
                <c:choose>
                    <c:when test="${empty messages}">
                        <p class="muted">还没有消息，打个招呼吧。</p>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${messages}" var="msg">
                            <div class="buddy-msg ${msg.mine ? 'buddy-msg-mine' : ''}">
                                <div class="buddy-msg-head">
                                    <span><c:out value="${msg.fromName}"/> → <c:out value="${msg.toName}"/></span>
                                    <span class="muted"><c:out value="${msg.createTimeText}"/></span>
                                </div>
                                <p><c:out value="${msg.content}"/></p>
                            </div>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>

            <form class="buddy-msg-form" data-message-form>
                <label class="pick-field">
                    <span>发给</span>
                    <select class="form-select" name="toUserId" required>
                        <c:if test="${not post.owner}">
                            <option value="${post.userId}"><c:out value="${post.authorName}"/></option>
                        </c:if>
                        <c:if test="${post.owner}">
                            <c:forEach items="${applies}" var="apply">
                                <c:if test="${apply.status == 1}">
                                    <option value="${apply.userId}"><c:out value="${apply.userName}"/></option>
                                </c:if>
                            </c:forEach>
                        </c:if>
                    </select>
                </label>
                <input class="form-input" name="content" maxlength="300" required placeholder="说点什么…">
                <button class="btn btn-primary btn-sm" type="submit">发送</button>
            </form>
        </section>
    </c:if>

    <p><a class="btn btn-ghost btn-sm" href="${ctx}/buddy">← 返回饭搭子列表</a></p>
</main>

<script src="${ctx}/static/js/buddy.js"></script>
</body>
</html>
