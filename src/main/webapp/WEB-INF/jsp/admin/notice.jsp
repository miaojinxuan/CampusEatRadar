<%-- 公告管理：管理员页；顶部按发布状态筛选，左侧新增/编辑，右侧列表；写操作统一走表单 POST。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>公告管理 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="notices"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>公告管理</h1>
                <p class="muted">公告、新档口与今日特价统一在这里维护。</p>
            </div>
            <div>
                <a class="btn btn-primary btn-sm" href="${ctx}/admin/notices?new=1">新增公告</a>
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

        <nav class="audit-tabs" aria-label="公告状态筛选">
            <a class="${empty status ? 'active' : ''}" href="${ctx}/admin/notices">
                全部 (${totalCount})
            </a>
            <a class="${status == 1 ? 'active' : ''}" href="${ctx}/admin/notices?status=1">
                已发布 (${publishedCount})
            </a>
            <a class="${status == 0 ? 'active' : ''}" href="${ctx}/admin/notices?status=0">
                已下线 (${offlineCount})
            </a>
        </nav>

        <div class="admin-dish-grid" data-editor-drawer
             data-auto-open="${not empty form.id or not empty error}">
            <section class="admin-card">
                <h2 class="card-title">${empty form.id ? '新增公告' : '编辑公告'}</h2>
                <form method="post" action="${ctx}/admin/notice/save">
                    <input type="hidden" name="id" value="${form.id}">

                    <div class="form-group">
                        <label class="form-label" for="noticeTitle">标题</label>
                        <input class="form-input" id="noticeTitle" type="text" name="title"
                               maxlength="80" required placeholder="如 周五新档口试营业"
                               value="${fn:escapeXml(form.title)}">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="noticeContent">内容</label>
                        <textarea class="form-input form-textarea" id="noticeContent" name="content"
                                  rows="6" maxlength="500" required
                                  placeholder="一句话说清时间、地点和变化"><c:out value="${form.content}"/></textarea>
                        <p class="form-help">最多 500 字，前台按纯文本展示。</p>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="noticeType">类型</label>
                            <select class="form-select" id="noticeType" name="type">
                                <c:forEach items="${noticeTypes}" var="label" varStatus="st">
                                    <option value="${st.index + 1}" ${form.type == st.index + 1 ? 'selected' : ''}>
                                        <c:out value="${label}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="noticeStatus">状态</label>
                            <select class="form-select" id="noticeStatus" name="status">
                                <option value="1" ${form.status == 1 ? 'selected' : ''}>发布</option>
                                <option value="0" ${form.status == 0 ? 'selected' : ''}>下线</option>
                            </select>
                        </div>
                    </div>

                    <div class="form-actions form-actions-row">
                        <button class="btn btn-primary btn-sm" type="submit">保存公告</button>
                        <c:if test="${not empty form.id}">
                            <a class="btn btn-ghost btn-sm" href="${ctx}/admin/notices">取消编辑</a>
                        </c:if>
                    </div>
                </form>
            </section>

            <section class="admin-card">
                <div class="admin-card-head">
                    <h2>公告列表</h2>
                    <span class="muted">共 ${fn:length(notices)} 条</span>
                </div>

                <c:choose>
                    <c:when test="${empty notices}">
                        <div class="empty-state">
                            <c:choose>
                                <c:when test="${empty status}">还没有公告，先在左侧新增一条。</c:when>
                                <c:otherwise>当前状态下没有公告，切换到“全部”看看。</c:otherwise>
                            </c:choose>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-scroll">
                            <table class="admin-table">
                                <thead>
                                <tr>
                                    <th>标题</th>
                                    <th>类型</th>
                                    <th>状态</th>
                                    <th>更新时间</th>
                                    <th>操作</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${notices}" var="row">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${row.title}"/></strong>
                                            <div class="muted cell-clamp"><c:out value="${row.content}"/></div>
                                        </td>
                                        <td><c:out value="${row.typeDesc}"/></td>
                                        <td>
                                            <span class="status ${row.status == 1 ? 'status-ok' : 'status-pending'}">
                                                <c:out value="${row.statusDesc}"/>
                                            </span>
                                        </td>
                                        <td><c:out value="${row.updateTime}"/></td>
                                        <td class="actions">
                                            <a class="btn btn-ghost btn-sm"
                                               href="${ctx}/admin/notices?editId=${row.id}">编辑</a>
                                            <form method="post" action="${ctx}/admin/notice/${row.id}/status">
                                                <input type="hidden" name="status" value="${row.status == 1 ? 0 : 1}">
                                                <button class="btn btn-ghost btn-sm" type="submit">
                                                    ${row.status == 1 ? '下线' : '发布'}
                                                </button>
                                            </form>
                                            <form method="post" action="${ctx}/admin/notice/${row.id}/delete">
                                                <button class="btn btn-ghost btn-sm" type="submit">删除</button>
                                            </form>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </main>
</div>

<script src="${ctx}/static/js/admin-drawer.js?v=20261208" defer></script>
</body>
</html>
