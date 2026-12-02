<%-- 宝藏审核：管理员页；按状态分页，待审行支持通过/驳回/合并，已发布行支持下线。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>宝藏审核 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="spots"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>宝藏审核</h1>
                <p class="muted">学生投稿的校外宝藏；通过后进入前台，重复投稿优先合并。</p>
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

        <nav class="spot-tabs" aria-label="审核状态">
            <a class="${status == 0 ? 'active' : ''}" href="${ctx}/admin/spots?status=0">待审核</a>
            <a class="${status == 1 ? 'active' : ''}" href="${ctx}/admin/spots?status=1">已发布</a>
            <a class="${status == 2 ? 'active' : ''}" href="${ctx}/admin/spots?status=2">已驳回</a>
            <a class="${status == 3 ? 'active' : ''}" href="${ctx}/admin/spots?status=3">已合并</a>
            <a class="${status == 4 ? 'active' : ''}" href="${ctx}/admin/spots?status=4">已下线</a>
        </nav>

        <section class="admin-card">
            <div class="admin-card-head">
                <h2>
                    <c:choose>
                        <c:when test="${status == 0}">待审核投稿</c:when>
                        <c:when test="${status == 1}">已发布宝藏</c:when>
                        <c:when test="${status == 2}">已驳回投稿</c:when>
                        <c:when test="${status == 3}">已合并投稿</c:when>
                        <c:otherwise>已下线宝藏</c:otherwise>
                    </c:choose>
                </h2>
                <span class="muted">共 ${page.total} 条</span>
            </div>

            <c:choose>
                <c:when test="${empty page.list}">
                    <p class="muted">当前状态下没有记录。</p>
                </c:when>
                <c:otherwise>
                    <div class="table-wrap">
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>宝藏</th>
                                <th>位置</th>
                                <th>投稿人</th>
                                <th>想去/吃过</th>
                                <th>时间</th>
                                <th>状态</th>
                                <th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${page.list}" var="row">
                                <tr>
                                    <td>
                                        <strong><c:out value="${row.name}"/></strong>
                                        <div class="muted">
                                            <c:out value="${row.categoryDesc}"/> · <c:out value="${row.reason}"/>
                                        </div>
                                        <c:if test="${not empty row.similar}">
                                            <div class="similar-hint">
                                                相似：
                                                <c:forEach items="${row.similar}" var="sim" varStatus="st">
                                                    <c:if test="${!st.first}">、</c:if>
                                                    #${sim.id} <c:out value="${sim.name}"/>（<c:out value="${sim.statusDesc}"/>）
                                                </c:forEach>
                                            </div>
                                        </c:if>
                                    </td>
                                    <td>
                                        <c:out value="${row.address}"/>
                                        <c:if test="${not empty row.landmark}">
                                            <div class="muted"><c:out value="${row.landmark}"/></div>
                                        </c:if>
                                    </td>
                                    <td><c:out value="${row.submitterName}"/></td>
                                    <td>${row.wantCnt} / ${row.beenCnt}</td>
                                    <td><c:out value="${row.createTime}"/></td>
                                    <td>
                                        <span class="status ${row.status == 1 ? 'status-ok' : (row.status == 0 ? 'status-pending' : 'status-danger')}">
                                            <c:out value="${row.statusDesc}"/>
                                        </span>
                                        <c:if test="${row.status == 2 and not empty row.rejectReason}">
                                            <div class="muted"><c:out value="${row.rejectReason}"/></div>
                                        </c:if>
                                    </td>
                                    <td class="actions">
                                        <c:if test="${row.status == 0}">
                                            <form method="post" action="${ctx}/admin/spot/${row.id}/handle">
                                                <input type="hidden" name="action" value="approve">
                                                <button class="btn btn-primary btn-sm" type="submit">通过</button>
                                            </form>
                                            <form class="reject-form" method="post" action="${ctx}/admin/spot/${row.id}/handle">
                                                <input type="hidden" name="action" value="reject">
                                                <input class="field field-sm" type="text" name="rejectReason"
                                                       maxlength="200" placeholder="驳回原因" required>
                                                <button class="btn btn-ghost btn-sm" type="submit">驳回</button>
                                            </form>
                                            <form method="post" action="${ctx}/admin/spot/${row.id}/merge"
                                                  data-confirm="确认合并到目标宝藏？">
                                                <input class="field field-sm" type="number" name="targetId"
                                                       min="1" placeholder="目标 ID" required
                                                       list="similar-${row.id}">
                                                <datalist id="similar-${row.id}">
                                                    <c:forEach items="${row.similar}" var="sim">
                                                        <option value="${sim.id}">#${sim.id} <c:out value="${sim.name}"/></option>
                                                    </c:forEach>
                                                </datalist>
                                                <button class="btn btn-ghost btn-sm" type="submit">合并</button>
                                            </form>
                                        </c:if>
                                        <c:if test="${row.status == 1}">
                                            <form method="post" action="${ctx}/admin/spot/${row.id}/handle"
                                                  data-confirm="确认下线这家宝藏？">
                                                <input type="hidden" name="action" value="offline">
                                                <button class="btn btn-ghost btn-sm" type="submit">下线</button>
                                            </form>
                                            <a class="btn btn-ghost btn-sm" href="${ctx}/spots/${row.id}" target="_blank">查看</a>
                                        </c:if>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <c:if test="${page.totalPages > 1}">
                        <div class="pager">
                            <c:if test="${page.pageNum > 1}">
                                <a class="btn btn-ghost btn-sm"
                                   href="${ctx}/admin/spots?status=${status}&pageNum=${page.pageNum - 1}">上一页</a>
                            </c:if>
                            <span class="muted">第 ${page.pageNum} / ${page.totalPages} 页</span>
                            <c:if test="${page.pageNum < page.totalPages}">
                                <a class="btn btn-ghost btn-sm"
                                   href="${ctx}/admin/spots?status=${status}&pageNum=${page.pageNum + 1}">下一页</a>
                            </c:if>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
</div>

<script src="${ctx}/static/js/admin-spot.js?v=m11" defer></script>
</body>
</html>
