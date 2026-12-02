<%-- 后台标签管理：新增、改名/启停、合并与热门重算。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>标签管理 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="tags"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>标签管理</h1>
                <p class="muted">标签是菜品、评价、饭搭子的统一底座；同分类下规范化名唯一。</p>
            </div>
            <div>
                <form method="post" action="${ctx}/admin/tag/rebuild" style="display:inline">
                    <button class="btn btn-ghost btn-sm" type="submit">从历史标签重建</button>
                </form>
                <form method="post" action="${ctx}/admin/tag/recalc" style="display:inline">
                    <button class="btn btn-ghost btn-sm" type="submit">重算热门</button>
                </form>
            </div>
        </div>

        <c:if test="${not empty message}">
            <div class="alert alert-success"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <div class="admin-kpi-grid">
            <div class="admin-kpi">
                <span>当前列表</span>
                <strong>${fn:length(rows)}</strong>
            </div>
            <div class="admin-kpi">
                <span>待审标签</span>
                <strong class="${dashboard.pendingTag > 0 ? 'kpi-warn' : ''}">${dashboard.pendingTag}</strong>
            </div>
        </div>

        <nav class="audit-tabs" aria-label="标签状态">
            <a class="${empty status ? 'active' : ''}" href="${ctx}/admin/tags">全部</a>
            <a class="${status == 0 ? 'active' : ''}" href="${ctx}/admin/tags?status=0">待审</a>
            <a class="${status == 1 ? 'active' : ''}" href="${ctx}/admin/tags?status=1">启用</a>
            <a class="${status == 2 ? 'active' : ''}" href="${ctx}/admin/tags?status=2">禁用</a>
        </nav>

        <section class="admin-card">
            <h2 class="card-title">新增标签</h2>
            <form method="post" action="${ctx}/admin/tag/save" class="form-row form-row-3">
                <div class="form-group">
                    <label class="form-label" for="newName">标签名</label>
                    <input class="form-input" id="newName" name="name" maxlength="10" required>
                </div>
                <div class="form-group">
                    <label class="form-label" for="newScope">分类</label>
                    <select class="form-select" id="newScope" name="scope">
                        <option value="1">兴趣</option>
                        <option value="2">口味</option>
                        <option value="3">场景</option>
                        <option value="4" selected>通用</option>
                    </select>
                </div>
                <div class="form-group tag-apply-action">
                    <button class="btn btn-primary btn-sm" type="submit">新增并启用</button>
                </div>
            </form>
        </section>

        <section class="admin-card">
            <div class="table-scroll">
                <table class="admin-table">
                    <thead>
                    <tr>
                        <th>ID</th>
                        <th>标签名</th>
                        <th>分类</th>
                        <th>状态</th>
                        <th>使用次数</th>
                        <th>热门分</th>
                        <th>保存</th>
                        <th>合并到</th>
                    </tr>
                    </thead>
                    <tbody>
                    <c:forEach items="${rows}" var="tag">
                        <tr>
                            <td>${tag.id}</td>
                            <td>
                                <form id="save-${tag.id}" method="post" action="${ctx}/admin/tag/${tag.id}/save"></form>
                                <input class="form-input" form="save-${tag.id}" name="name" maxlength="10"
                                       value="${fn:escapeXml(tag.name)}" required>
                            </td>
                            <td>
                                <select class="form-select" form="save-${tag.id}" name="scope">
                                    <option value="1" ${tag.scope == 1 ? 'selected' : ''}>兴趣</option>
                                    <option value="2" ${tag.scope == 2 ? 'selected' : ''}>口味</option>
                                    <option value="3" ${tag.scope == 3 ? 'selected' : ''}>场景</option>
                                    <option value="4" ${tag.scope == 4 ? 'selected' : ''}>通用</option>
                                </select>
                            </td>
                            <td>
                                <select class="form-select" form="save-${tag.id}" name="status">
                                    <option value="0" ${tag.status == 0 ? 'selected' : ''}>待审</option>
                                    <option value="1" ${tag.status == 1 ? 'selected' : ''}>启用</option>
                                    <option value="2" ${tag.status == 2 ? 'selected' : ''}>禁用</option>
                                </select>
                            </td>
                            <td>${tag.useCount}</td>
                            <td>${tag.hotScore}</td>
                            <td>
                                <button class="btn btn-primary btn-sm" type="submit" form="save-${tag.id}">保存</button>
                            </td>
                            <td>
                                <form method="post" action="${ctx}/admin/tag/${tag.id}/merge" class="inline-reason">
                                    <select class="form-select" name="targetId" required>
                                        <option value="">选择目标</option>
                                        <c:forEach items="${allTags}" var="target">
                                            <c:if test="${target.id != tag.id}">
                                                <option value="${target.id}">
                                                    <c:out value="${target.scopeDesc} · ${target.name}"/>
                                                </option>
                                            </c:if>
                                        </c:forEach>
                                    </select>
                                    <button class="btn btn-ghost btn-sm" type="submit">合并</button>
                                </form>
                            </td>
                        </tr>
                    </c:forEach>
                    <c:if test="${empty rows}">
                        <tr>
                            <td colspan="8">
                                <div class="empty-state"><p>没有符合条件的标签。</p></div>
                            </td>
                        </tr>
                    </c:if>
                    </tbody>
                </table>
            </div>
        </section>
    </main>
</div>

</body>
</html>
