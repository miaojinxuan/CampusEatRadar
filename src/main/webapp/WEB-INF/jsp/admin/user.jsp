<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>用户管理 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="users"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>用户管理</h1>
                <p class="muted">共 ${page.total} 个账号，当前第 ${page.pageNum} / ${page.totalPages} 页。</p>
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

        <section class="admin-card">
            <form class="admin-filter" method="get" action="${ctx}/admin/users">
                <div class="form-group">
                    <label class="form-label" for="keyword">关键词</label>
                    <input class="form-input" id="keyword" name="keyword" type="text"
                           value="${fn:escapeXml(keyword)}" placeholder="账号或昵称">
                </div>
                <div class="form-group">
                    <label class="form-label" for="role">角色</label>
                    <select class="form-select" id="role" name="role">
                        <option value="">全部角色</option>
                        <option value="STUDENT" <c:if test="${role == 'STUDENT'}">selected</c:if>>学生</option>
                        <option value="ADMIN" <c:if test="${role == 'ADMIN'}">selected</c:if>>管理员</option>
                        <option value="STALL" <c:if test="${role == 'STALL'}">selected</c:if>>档口</option>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label" for="status">状态</label>
                    <select class="form-select" id="status" name="status">
                        <option value="">全部状态</option>
                        <option value="1" <c:if test="${status == 1}">selected</c:if>>启用</option>
                        <option value="2" <c:if test="${status == 2}">selected</c:if>>待审核</option>
                        <option value="3" <c:if test="${status == 3}">selected</c:if>>已驳回</option>
                        <option value="0" <c:if test="${status == 0}">selected</c:if>>禁用</option>
                    </select>
                </div>
                <div class="form-group">
                    <button class="btn btn-primary btn-sm" type="submit">筛选</button>
                    <a class="btn btn-ghost btn-sm" href="${ctx}/admin/users">重置</a>
                </div>
            </form>
        </section>

        <section class="admin-card" style="margin-top: 16px;">
            <c:choose>
                <c:when test="${empty page.list}">
                    <div class="empty-state">没有匹配的账号，换个关键词试试。</div>
                </c:when>
                <c:otherwise>
                    <div style="overflow-x: auto;">
                        <table class="admin-table">
                            <thead>
                            <tr>
                                <th>ID</th>
                                <th>账号</th>
                                <th>昵称</th>
                                <th>角色</th>
                                <th>所属食堂</th>
                                <th>所属档口</th>
                                <th>状态</th>
                                <th>信用分</th>
                                <th>创建时间</th>
                                <th>最近登录</th>
                                <th>操作</th>
                            </tr>
                            </thead>
                            <tbody>
                            <c:forEach items="${page.list}" var="u">
                                <tr>
                                    <td>${u.id}</td>
                                    <td><c:out value="${u.username}"/></td>
                                    <td><c:out value="${u.nickname}"/></td>
                                    <td><c:out value="${u.roleDesc}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty u.canteenName}"><c:out value="${u.canteenName}"/></c:when>
                                            <c:when test="${not empty u.canteenId}">#${u.canteenId}</c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${not empty u.stallName}"><c:out value="${u.stallName}"/></c:when>
                                            <c:when test="${not empty u.stallId}">#${u.stallId}</c:when>
                                            <c:otherwise>—</c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${u.status == 1}">
                                                <span class="status status-ok">启用</span>
                                            </c:when>
                                            <c:when test="${u.status == 2}">
                                                <span class="status status-pending">待审核</span>
                                            </c:when>
                                            <c:when test="${u.status == 3}">
                                                <span class="status status-danger">已驳回</span>
                                            </c:when>
                                            <c:otherwise>
                                                <span class="status status-danger">禁用</span>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td>${u.credit}</td>
                                    <td><c:out value="${u.createTime}"/></td>
                                    <td>
                                        <c:choose>
                                            <c:when test="${empty u.lastLoginTime}">—</c:when>
                                            <c:otherwise><c:out value="${u.lastLoginTime}"/></c:otherwise>
                                        </c:choose>
                                    </td>
                                    <td class="actions">
                                        <c:choose>
                                            <c:when test="${u.status == 2}">
                                                <form method="post" action="${ctx}/admin/user/${u.id}/approve">
                                                    <button class="btn btn-primary btn-sm" type="submit">通过</button>
                                                </form>
                                                <form method="post" action="${ctx}/admin/user/${u.id}/reject">
                                                    <input class="form-input" type="text" name="reason"
                                                           maxlength="200" placeholder="驳回原因（选填）"
                                                           style="width:120px;">
                                                    <button class="btn btn-ghost btn-sm" type="submit">驳回</button>
                                                </form>
                                            </c:when>
                                            <c:when test="${u.status == 3}">
                                                <form method="post" action="${ctx}/admin/user/${u.id}/approve">
                                                    <button class="btn btn-primary btn-sm" type="submit">重新通过</button>
                                                </form>
                                            </c:when>
                                            <c:otherwise>
                                                <form method="post" action="${ctx}/admin/user/${u.id}/status">
                                                    <c:choose>
                                                        <c:when test="${u.status == 1}">
                                                            <input type="hidden" name="status" value="0">
                                                            <button class="btn btn-ghost btn-sm" type="submit">禁用</button>
                                                        </c:when>
                                                        <c:otherwise>
                                                            <input type="hidden" name="status" value="1">
                                                            <button class="btn btn-primary btn-sm" type="submit">启用</button>
                                                        </c:otherwise>
                                                    </c:choose>
                                                </form>
                                            </c:otherwise>
                                        </c:choose>
                                    </td>
                                </tr>
                            </c:forEach>
                            </tbody>
                        </table>
                    </div>

                    <c:if test="${page.totalPages > 1}">
                        <c:url var="prevUrl" value="/admin/users">
                            <c:param name="pageNum" value="${page.pageNum - 1}"/>
                            <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                            <c:if test="${not empty role}"><c:param name="role" value="${role}"/></c:if>
                            <c:if test="${not empty status}"><c:param name="status" value="${status}"/></c:if>
                        </c:url>
                        <c:url var="nextUrl" value="/admin/users">
                            <c:param name="pageNum" value="${page.pageNum + 1}"/>
                            <c:if test="${not empty keyword}"><c:param name="keyword" value="${keyword}"/></c:if>
                            <c:if test="${not empty role}"><c:param name="role" value="${role}"/></c:if>
                            <c:if test="${not empty status}"><c:param name="status" value="${status}"/></c:if>
                        </c:url>
                        <div class="pagination">
                            <c:if test="${page.pageNum > 1}">
                                <a href="${prevUrl}">上一页</a>
                            </c:if>
                            <span>第 ${page.pageNum} / ${page.totalPages} 页</span>
                            <c:if test="${page.pageNum < page.totalPages}">
                                <a href="${nextUrl}">下一页</a>
                            </c:if>
                        </div>
                    </c:if>
                </c:otherwise>
            </c:choose>
        </section>
    </main>
</div>

</body>
</html>
