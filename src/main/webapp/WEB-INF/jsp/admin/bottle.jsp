<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>漂流瓶审核 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="bottle"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>漂流瓶审核</h1>
                <p class="muted">投瓶先审后发；回应先发后审；举报成立后隐藏目标。</p>
            </div>
            <div>
                <span class="muted"><c:out value="${sessionScope.loginUser.nickname}"/></span>
                <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
            </div>
        </div>

        <c:if test="${not empty message}">
            <div class="alert alert-success"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <nav class="audit-tabs" aria-label="漂流瓶状态">
            <a class="${empty status ? 'active' : ''}" href="${ctx}/admin/bottle">全部</a>
            <c:forEach begin="0" end="4" var="i">
                <a class="${status == i ? 'active' : ''}" href="${ctx}/admin/bottle?status=${i}">
                    <c:out value="${labels[i]}"/>
                </a>
            </c:forEach>
        </nav>

        <form class="admin-filter" method="get" action="${ctx}/admin/bottle">
            <input class="form-input" type="text" name="keyword" maxlength="40"
                   placeholder="搜索瓶子正文" value="${fn:escapeXml(keyword)}">
            <button class="btn btn-ghost btn-sm" type="submit">搜索</button>
        </form>

        <section class="admin-card">
            <div class="section-head"><h2>瓶子列表</h2></div>
            <div class="table-scroll">
                <table class="admin-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>用户</th>
                        <th>类型</th>
                        <th>内容</th>
                        <th>关联菜品</th>
                        <th>回应</th>
                        <th>状态</th>
                        <th>风险 / 命中</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${page.list}" var="bottle">
                        <tr>
                            <td>${bottle.id}</td>
                            <td>${bottle.userId}</td>
                            <td><c:out value="${bottle.typeDesc}"/></td>
                            <td class="cell-wrap"><c:out value="${bottle.content}"/></td>
                            <td><c:out value="${bottle.dishName}"/></td>
                            <td>${bottle.replyCnt}/5</td>
                            <td><span class="chip"><c:out value="${bottle.statusDesc}"/></span></td>
                            <td class="cell-wrap">
                                <c:if test="${not empty bottle.riskScore}">
                                    <strong>${bottle.riskScore}</strong>
                                    · <c:out value="${bottle.moderationSourceDesc}"/>
                                </c:if>
                                <c:if test="${not empty bottle.moderationReason}">
                                    <div class="muted"><c:out value="${bottle.moderationReason}"/></div>
                                </c:if>
                            </td>
                            <td class="cell-actions">
                                <a class="btn btn-ghost btn-sm" href="${ctx}/bottle/${bottle.id}" target="_blank">查看</a>
                                <c:if test="${bottle.status == 0}">
                                    <form method="post" action="${ctx}/admin/bottle/${bottle.id}/audit">
                                        <input type="hidden" name="action" value="approve">
                                        <button class="btn btn-primary btn-sm" type="submit">通过</button>
                                    </form>
                                    <form method="post" action="${ctx}/admin/bottle/${bottle.id}/audit" class="inline-reason">
                                        <input type="hidden" name="action" value="reject">
                                        <input class="form-input" name="reason" maxlength="100" placeholder="驳回原因">
                                        <button class="btn btn-ghost btn-sm" type="submit">驳回</button>
                                    </form>
                                </c:if>
                                <c:if test="${bottle.status == 1 or bottle.status == 2}">
                                    <form method="post" action="${ctx}/admin/bottle/${bottle.id}/audit">
                                        <input type="hidden" name="action" value="offline">
                                        <button class="btn btn-ghost btn-sm" type="submit">下线</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty page.list}">
                        <tr><td colspan="9" class="muted">暂无数据</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
            <c:if test="${page.totalPages > 1}">
                <nav class="pager">
                    <c:if test="${page.pageNum > 1}">
                        <a class="btn btn-ghost btn-sm"
                           href="${ctx}/admin/bottle?pageNum=${page.pageNum - 1}${empty status ? '' : '&status='}${empty status ? '' : status}">上一页</a>
                    </c:if>
                    <span class="muted">第 ${page.pageNum} / ${page.totalPages} 页，共 ${page.total} 条</span>
                    <c:if test="${page.pageNum < page.totalPages}">
                        <a class="btn btn-ghost btn-sm"
                           href="${ctx}/admin/bottle?pageNum=${page.pageNum + 1}${empty status ? '' : '&status='}${empty status ? '' : status}">下一页</a>
                    </c:if>
                </nav>
            </c:if>
        </section>

        <section class="admin-card">
            <div class="section-head">
                <h2>待审回应</h2>
                <p class="muted">通过后展示在瓶子详情；隐藏后不再出现。</p>
            </div>
            <div class="table-scroll">
                <table class="admin-table">
                    <thead>
                    <tr><th>ID</th><th>瓶子</th><th>用户</th><th>回应</th><th>时间</th><th>风险 / 命中</th><th>操作</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${replies}" var="reply">
                        <tr>
                            <td>${reply.id}</td>
                            <td><a href="${ctx}/bottle/${reply.bottleId}" target="_blank">#${reply.bottleId}</a></td>
                            <td>${reply.userId}</td>
                            <td class="cell-wrap"><c:out value="${reply.content}"/></td>
                            <td><c:out value="${reply.ageDesc}"/></td>
                            <td class="cell-wrap">
                                <c:if test="${not empty reply.riskScore}">
                                    <strong>${reply.riskScore}</strong>
                                    · <c:out value="${reply.moderationSourceDesc}"/>
                                </c:if>
                                <c:if test="${not empty reply.moderationReason}">
                                    <div class="muted"><c:out value="${reply.moderationReason}"/></div>
                                </c:if>
                            </td>
                            <td class="cell-actions">
                                <form method="post" action="${ctx}/admin/bottle/reply/${reply.id}/audit">
                                    <input type="hidden" name="action" value="show">
                                    <button class="btn btn-primary btn-sm" type="submit">通过</button>
                                </form>
                                <form method="post" action="${ctx}/admin/bottle/reply/${reply.id}/audit">
                                    <input type="hidden" name="action" value="hide">
                                    <button class="btn btn-ghost btn-sm" type="submit">隐藏</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty replies}">
                        <tr><td colspan="7" class="muted">没有待审回应</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </section>

        <section class="admin-card">
            <div class="section-head">
                <h2>待处理举报</h2>
                <p class="muted">处理即视为举报成立：瓶子下线、回应隐藏。</p>
            </div>
            <div class="table-scroll">
                <table class="admin-table">
                    <thead>
                    <tr><th>ID</th><th>对象</th><th>原因</th><th>内容</th><th>时间</th><th>操作</th></tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${reports}" var="report">
                        <tr>
                            <td>${report.id}</td>
                            <td>
                                <c:choose>
                                    <c:when test="${report.targetType == 1}">瓶子 #${report.targetId}</c:when>
                                    <c:otherwise>回应 #${report.targetId}</c:otherwise>
                                </c:choose>
                            </td>
                            <td><c:out value="${report.reason}"/></td>
                            <td class="cell-wrap"><c:out value="${report.targetContent}"/></td>
                            <td><c:out value="${report.createTime}"/></td>
                            <td class="cell-actions">
                                <form method="post" action="${ctx}/admin/bottle/report/${report.id}/handle">
                                    <button class="btn btn-primary btn-sm" type="submit">处理并隐藏</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty reports}">
                        <tr><td colspan="6" class="muted">没有待处理举报</td></tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</div>

</body>
</html>
