<%-- 后台饭搭子审核：待审优先，通过/驳回/下线；所有用户文本走 c:out。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>饭搭子审核 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="buddy"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>饭搭子审核</h1>
                <p class="muted">先审后发：通过后进入招募列表；驳回需填写原因并通知发起人。</p>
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

        <nav class="audit-tabs" aria-label="饭搭子状态">
            <a class="${empty status ? 'active' : ''}" href="${ctx}/admin/buddy">全部</a>
            <a class="${status == 0 ? 'active' : ''}" href="${ctx}/admin/buddy?status=0">待审核</a>
            <a class="${status == 1 ? 'active' : ''}" href="${ctx}/admin/buddy?status=1">招募中</a>
            <a class="${status == 2 ? 'active' : ''}" href="${ctx}/admin/buddy?status=2">已满</a>
            <a class="${status == 3 ? 'active' : ''}" href="${ctx}/admin/buddy?status=3">已结束</a>
            <a class="${status == 4 ? 'active' : ''}" href="${ctx}/admin/buddy?status=4">已下线</a>
        </nav>

        <section class="admin-card">
            <div class="table-scroll">
                <table class="admin-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>标题 / 内容</th>
                        <th>类型</th>
                        <th>发起人</th>
                        <th>时间 / 地点</th>
                        <th>人数</th>
                        <th>状态</th>
                        <th>操作</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${page.list}" var="post">
                        <tr>
                            <td>${post.id}</td>
                            <td>
                                <strong><c:out value="${post.title}"/></strong>
                                <p class="muted"><c:out value="${post.content}"/></p>
                                <div class="chip-row">
                                    <c:forEach items="${post.tags}" var="tag">
                                        <span class="chip">#<c:out value="${tag.name}"/></span>
                                    </c:forEach>
                                </div>
                            </td>
                            <td><c:out value="${post.activityDesc}"/></td>
                            <td><c:out value="${post.authorName}"/><br><span class="muted">信用 ${post.authorCredit}</span></td>
                            <td><c:out value="${post.startTimeText}"/><br><span class="muted"><c:out value="${post.location}"/></span></td>
                            <td>${post.joinedCount}/${post.maxMembers}</td>
                            <td><span class="buddy-status">${post.statusDesc}</span></td>
                            <td class="actions">
                                <c:if test="${post.status == 0}">
                                    <form method="post" action="${ctx}/admin/buddy/${post.id}/audit">
                                        <input type="hidden" name="action" value="approve">
                                        <button class="btn btn-primary btn-sm" type="submit">通过</button>
                                    </form>
                                    <form method="post" action="${ctx}/admin/buddy/${post.id}/audit" class="inline-reason">
                                        <input type="hidden" name="action" value="reject">
                                        <input class="form-input" name="reason" maxlength="100" placeholder="驳回原因">
                                        <button class="btn btn-ghost btn-sm" type="submit">驳回</button>
                                    </form>
                                </c:if>
                                <c:if test="${post.status == 1 or post.status == 2}">
                                    <form method="post" action="${ctx}/admin/buddy/${post.id}/audit">
                                        <input type="hidden" name="action" value="offline">
                                        <button class="btn btn-ghost btn-sm" type="submit">下线</button>
                                    </form>
                                </c:if>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty page.list}">
                        <tr>
                            <td colspan="8">
                                <div class="empty-state"><p>当前没有需要处理的饭搭子。</p></div>
                            </td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>

            <c:if test="${page.totalPages > 1}">
                <nav class="pager" aria-label="分页">
                    <c:if test="${page.pageNum > 1}">
                        <a class="btn btn-ghost btn-sm"
                           href="${ctx}/admin/buddy?status=${status}&pageNum=${page.pageNum - 1}">上一页</a>
                    </c:if>
                    <span class="muted">第 ${page.pageNum} / ${page.totalPages} 页，共 ${page.total} 条</span>
                    <c:if test="${page.pageNum < page.totalPages}">
                        <a class="btn btn-ghost btn-sm"
                           href="${ctx}/admin/buddy?status=${status}&pageNum=${page.pageNum + 1}">下一页</a>
                    </c:if>
                </nav>
            </c:if>
        </section>
    </main>
</div>

</body>
</html>
