<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>举报与申诉 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="${tab == 'appeal' ? 'appeals' : 'reports'}"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>举报与申诉</h1>
                <p class="muted">折叠影响前台展示，删除会触发菜品分数重算。</p>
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

        <nav class="audit-tabs" aria-label="队列切换">
            <a class="${tab == 'report' ? 'active' : ''}" href="${ctx}/admin/reports?tab=report&amp;status=0">
                举报队列 (${dashboard.pendingReport})
            </a>
            <a class="${tab == 'appeal' ? 'active' : ''}" href="${ctx}/admin/reports?tab=appeal&amp;status=0">
                申诉队列 (${dashboard.pendingAppeal})
            </a>
        </nav>

        <form class="admin-toolbar" method="get" action="${ctx}/admin/reports">
            <input type="hidden" name="tab" value="${tab}">
            <label class="muted" for="statusFilter">状态</label>
            <select id="statusFilter" class="field field-sm" name="status">
                <option value="0" ${status == 0 ? 'selected' : ''}>待处理</option>
                <c:choose>
                    <c:when test="${tab == 'appeal'}">
                        <option value="1" ${status == 1 ? 'selected' : ''}>已通过</option>
                        <option value="2" ${status == 2 ? 'selected' : ''}>已驳回</option>
                    </c:when>
                    <c:otherwise>
                        <option value="1" ${status == 1 ? 'selected' : ''}>已折叠</option>
                        <option value="2" ${status == 2 ? 'selected' : ''}>已删除</option>
                        <option value="3" ${status == 3 ? 'selected' : ''}>已驳回</option>
                    </c:otherwise>
                </c:choose>
            </select>
            <button class="btn btn-primary btn-sm" type="submit">筛选</button>
        </form>

        <c:choose>
            <c:when test="${tab == 'appeal'}">
                <section class="admin-card">
                    <c:choose>
                        <c:when test="${empty page.list}">
                            <p class="muted">当前没有符合条件的申诉。</p>
                        </c:when>
                        <c:otherwise>
                            <div class="table-wrap">
                                <table class="admin-table">
                                    <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>评价摘要</th>
                                        <th>申诉人</th>
                                        <th>申诉理由</th>
                                        <th>状态</th>
                                        <th>时间</th>
                                        <th>操作</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach items="${page.list}" var="row">
                                        <tr>
                                            <td>${row.id}</td>
                                            <td class="cell-clamp">
                                                <c:out value="${row.reviewContent}"/>
                                                <div class="muted">
                                                    <c:out value="${row.dishName}"/>
                                                    · ${row.scoreOverall} 星
                                                    <c:choose>
                                                        <c:when test="${row.deleted == 1}">· 已删除</c:when>
                                                        <c:when test="${row.visibleStatus == 1}">· 已折叠</c:when>
                                                    </c:choose>
                                                </div>
                                            </td>
                                            <td><c:out value="${row.userNickname}"/></td>
                                            <td class="cell-clamp"><c:out value="${row.content}"/></td>
                                            <td>
                                                <span class="status ${row.status == 0 ? 'status-pending' : (row.status == 1 ? 'status-ok' : 'status-danger')}">
                                                    <c:out value="${row.statusDesc}"/>
                                                </span>
                                            </td>
                                            <td><c:out value="${row.createTime}"/></td>
                                            <td class="actions">
                                                <c:if test="${row.status == 0}">
                                                    <form method="post" action="${ctx}/admin/appeal/${row.id}/handle">
                                                        <input type="hidden" name="action" value="approve">
                                                        <button class="btn btn-primary btn-sm" type="submit">恢复展示</button>
                                                    </form>
                                                    <form method="post" action="${ctx}/admin/appeal/${row.id}/handle">
                                                        <input type="hidden" name="action" value="reject">
                                                        <button class="btn btn-ghost btn-sm" type="submit">驳回</button>
                                                    </form>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:when>
            <c:otherwise>
                <section class="admin-card">
                    <c:choose>
                        <c:when test="${empty page.list}">
                            <p class="muted">当前没有符合条件的举报。</p>
                        </c:when>
                        <c:otherwise>
                            <div class="table-wrap">
                                <table class="admin-table">
                                    <thead>
                                    <tr>
                                        <th>ID</th>
                                        <th>评价摘要</th>
                                        <th>举报人</th>
                                        <th>理由</th>
                                        <th>状态</th>
                                        <th>时间</th>
                                        <th>操作</th>
                                    </tr>
                                    </thead>
                                    <tbody>
                                    <c:forEach items="${page.list}" var="row">
                                        <tr>
                                            <td>${row.id}</td>
                                            <td class="cell-clamp">
                                                <c:out value="${row.reviewContent}"/>
                                                <div class="muted">
                                                    <c:out value="${row.dishName}"/>
                                                    · ${row.scoreOverall} 星
                                                    <c:choose>
                                                        <c:when test="${row.deleted == 1}">· 已删除</c:when>
                                                        <c:when test="${row.visibleStatus == 1}">· 已折叠</c:when>
                                                    </c:choose>
                                                </div>
                                            </td>
                                            <td><c:out value="${row.reporterName}"/></td>
                                            <td class="cell-clamp">
                                                <c:out value="${row.reasonTypeDesc}"/>
                                                <c:if test="${not empty row.reason}">
                                                    <div class="muted"><c:out value="${row.reason}"/></div>
                                                </c:if>
                                            </td>
                                            <td>
                                                <span class="status ${row.status == 0 ? 'status-pending' : (row.status == 3 ? 'status-ok' : 'status-danger')}">
                                                    <c:out value="${row.statusDesc}"/>
                                                </span>
                                            </td>
                                            <td><c:out value="${row.createTime}"/></td>
                                            <td class="actions">
                                                <c:if test="${row.status == 0}">
                                                    <form method="post" action="${ctx}/admin/report/${row.id}/handle">
                                                        <input type="hidden" name="action" value="fold">
                                                        <button class="btn btn-ghost btn-sm" type="submit">折叠</button>
                                                    </form>
                                                    <form method="post" action="${ctx}/admin/report/${row.id}/handle">
                                                        <input type="hidden" name="action" value="delete">
                                                        <button class="btn btn-primary btn-sm" type="submit">删除</button>
                                                    </form>
                                                    <form method="post" action="${ctx}/admin/report/${row.id}/handle">
                                                        <input type="hidden" name="action" value="reject">
                                                        <button class="btn btn-ghost btn-sm" type="submit">驳回</button>
                                                    </form>
                                                </c:if>
                                            </td>
                                        </tr>
                                    </c:forEach>
                                    </tbody>
                                </table>
                            </div>
                        </c:otherwise>
                    </c:choose>
                </section>
            </c:otherwise>
        </c:choose>

        <c:if test="${page.totalPages > 1}">
            <nav class="pager" aria-label="分页">
                <c:if test="${page.pageNum > 1}">
                    <a class="btn btn-ghost btn-sm"
                       href="${ctx}/admin/reports?tab=${tab}&amp;status=${status}&amp;pageNum=${page.pageNum - 1}">上一页</a>
                </c:if>
                <span class="muted">第 ${page.pageNum} / ${page.totalPages} 页，共 ${page.total} 条</span>
                <c:if test="${page.pageNum < page.totalPages}">
                    <a class="btn btn-ghost btn-sm"
                       href="${ctx}/admin/reports?tab=${tab}&amp;status=${status}&amp;pageNum=${page.pageNum + 1}">下一页</a>
                </c:if>
            </nav>
        </c:if>
    </main>
</div>

</body>
</html>
