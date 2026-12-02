<%-- 档口管理：管理员页；左侧新增/编辑，右侧列表；支持按食堂、状态、关键字筛选。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<%@ taglib prefix="fmt" uri="http://java.sun.com/jsp/jstl/fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>档口管理 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="stalls"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>档口管理</h1>
                <p class="muted">维护食堂下的档口、负责人与启停状态；停用后前台不再展示该档口菜品。</p>
            </div>
            <div>
                <a class="btn btn-primary btn-sm" href="${ctx}/admin/stalls?new=1">新增档口</a>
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

        <nav class="audit-tabs" aria-label="档口状态筛选">
            <a class="${empty status ? 'active' : ''}" href="${ctx}/admin/stalls">
                全部 (${totalCount})
            </a>
            <a class="${status == 1 ? 'active' : ''}" href="${ctx}/admin/stalls?status=1">
                启用 (${enabledCount})
            </a>
            <a class="${status == 0 ? 'active' : ''}" href="${ctx}/admin/stalls?status=0">
                停用 (${disabledCount})
            </a>
        </nav>

        <form class="admin-filter-bar" method="get" action="${ctx}/admin/stalls">
            <select class="form-select" name="canteenId">
                <option value="">全部食堂</option>
                <c:forEach items="${canteens}" var="canteen">
                    <option value="${canteen.id}" ${canteenId == canteen.id ? 'selected' : ''}>
                        <c:out value="${canteen.name}"/>
                    </option>
                </c:forEach>
            </select>
            <input class="form-input" type="text" name="keyword" maxlength="40"
                   placeholder="搜索档口名" value="${fn:escapeXml(keyword)}">
            <button class="btn btn-primary btn-sm" type="submit">筛选</button>
            <a class="btn btn-ghost btn-sm" href="${ctx}/admin/stalls">重置</a>
        </form>

        <div class="admin-dish-grid" data-editor-drawer
             data-auto-open="${not empty form.id or not empty error}">
            <section class="admin-card">
                <h2 class="card-title">${empty form.id ? '新增档口' : '编辑档口'}</h2>
                <form method="post" action="${ctx}/admin/stall/save">
                    <input type="hidden" name="id" value="${form.id}">

                    <div class="form-group">
                        <label class="form-label" for="stallName">档口名称</label>
                        <input class="form-input" id="stallName" type="text" name="name"
                               maxlength="40" required placeholder="如 三楼川湘小炒"
                               value="${fn:escapeXml(form.name)}">
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="stallCanteen">所属食堂</label>
                            <select class="form-select" id="stallCanteen" name="canteenId" required>
                                <c:forEach items="${canteens}" var="canteen">
                                    <option value="${canteen.id}" ${form.canteenId == canteen.id ? 'selected' : ''}>
                                        <c:out value="${canteen.name}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="stallFloor">楼层</label>
                            <input class="form-input" id="stallFloor" type="number" name="floorNo"
                                   min="1" max="20" required value="${form.floorNo}">
                        </div>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="stallCategory">分类</label>
                            <select class="form-select" id="stallCategory" name="category" required>
                                <c:forEach items="${categories}" var="category">
                                    <option value="${category}" ${form.category == category ? 'selected' : ''}>
                                        <c:out value="${category}"/>
                                    </option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="stallSort">排序</label>
                            <input class="form-input" id="stallSort" type="number" name="sort"
                                   min="0" max="9999" value="${empty form.sort ? 0 : form.sort}">
                            <p class="form-help">同食堂同楼层，数字越小越靠前。</p>
                        </div>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="stallStatus">状态</label>
                        <select class="form-select" id="stallStatus" name="status">
                            <option value="1" ${form.status == 1 ? 'selected' : ''}>启用</option>
                            <option value="0" ${form.status == 0 ? 'selected' : ''}>停用</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="stallDescription">档口简介</label>
                        <textarea class="form-input form-textarea" id="stallDescription" name="description"
                                  rows="3" maxlength="200"
                                  placeholder="一句话说明主打菜品或特色"><c:out value="${form.description}"/></textarea>
                    </div>

                    <div class="form-actions form-actions-row">
                        <button class="btn btn-primary btn-sm" type="submit">保存档口</button>
                        <c:if test="${not empty form.id}">
                            <a class="btn btn-ghost btn-sm" href="${ctx}/admin/stalls">取消编辑</a>
                        </c:if>
                    </div>
                </form>

                <c:if test="${not empty form.id}">
                    <hr class="divider">
                    <h3 class="card-title">负责人绑定</h3>
                    <form method="post" action="${ctx}/admin/stall/${form.id}/manager">
                        <div class="form-group">
                            <label class="form-label" for="stallManager">负责人</label>
                            <select class="form-select" id="stallManager" name="managerId">
                                <option value="">未绑定</option>
                                <c:forEach items="${managers}" var="manager">
                                    <option value="${manager.id}" ${form.managerId == manager.id ? 'selected' : ''}>
                                        <c:out value="${manager.nickname}"/>（<c:out value="${manager.username}"/>）
                                    </option>
                                </c:forEach>
                            </select>
                            <p class="form-help">只能选择未绑定档口的 STALL 账号；换绑会自动解除原负责人。</p>
                        </div>
                        <div class="form-actions form-actions-row">
                            <button class="btn btn-primary btn-sm" type="submit">保存负责人</button>
                        </div>
                    </form>
                </c:if>
            </section>

            <section class="admin-card">
                <div class="admin-card-head">
                    <h2>档口列表</h2>
                    <span class="muted">共 ${fn:length(stalls)} 条</span>
                </div>

                <c:choose>
                    <c:when test="${empty stalls}">
                        <div class="empty-state">
                            <c:choose>
                                <c:when test="${empty status and empty keyword and empty canteenId}">
                                    还没有档口，先在左侧新增一个。
                                </c:when>
                                <c:otherwise>当前筛选条件下没有档口，换个条件试试。</c:otherwise>
                            </c:choose>
                        </div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-scroll">
                            <table class="admin-table">
                                <thead>
                                <tr>
                                    <th>档口</th>
                                    <th>食堂 / 楼层</th>
                                    <th>分类</th>
                                    <th>在售 / 均分</th>
                                    <th>负责人</th>
                                    <th>状态</th>
                                    <th>操作</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${stalls}" var="row">
                                    <tr>
                                        <td>
                                            <strong><c:out value="${row.name}"/></strong>
                                            <div class="muted cell-clamp">
                                                <c:choose>
                                                    <c:when test="${empty row.description}">暂无简介</c:when>
                                                    <c:otherwise><c:out value="${row.description}"/></c:otherwise>
                                                </c:choose>
                                            </div>
                                        </td>
                                        <td>
                                            <c:out value="${row.canteenName}"/> · ${row.floorNo}F
                                            <div class="muted">排序 ${row.sort}</div>
                                        </td>
                                        <td><c:out value="${row.category}"/></td>
                                        <td>
                                            ${row.dishCnt} 道
                                            <div class="muted">
                                                <c:choose>
                                                    <c:when test="${empty row.avgScore}">暂无评分</c:when>
                                                    <c:otherwise>
                                                        <fmt:formatNumber value="${row.avgScore}" pattern="0.00"/>
                                                    </c:otherwise>
                                                </c:choose>
                                            </div>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${empty row.managerName}">
                                                    <span class="muted">未绑定</span>
                                                </c:when>
                                                <c:otherwise><c:out value="${row.managerName}"/></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <span class="status ${row.status == 1 ? 'status-ok' : 'status-pending'}">
                                                ${row.status == 1 ? '启用' : '停用'}
                                            </span>
                                        </td>
                                        <td class="actions">
                                            <a class="btn btn-ghost btn-sm"
                                               href="${ctx}/admin/stalls?editId=${row.id}">编辑</a>
                                            <form method="post" action="${ctx}/admin/stall/${row.id}/status">
                                                <input type="hidden" name="status" value="${row.status == 1 ? 0 : 1}">
                                                <button class="btn btn-ghost btn-sm" type="submit">
                                                    ${row.status == 1 ? '停用' : '启用'}
                                                </button>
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
