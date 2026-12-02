<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>菜品管理 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="dishes"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>菜品管理</h1>
                <p class="muted">
                    共 ${page.total} 道菜，当前第 ${page.pageNum} / ${page.totalPages} 页。
                </p>
            </div>
            <div>
                <a class="btn btn-primary btn-sm" href="${ctx}/admin/dishes?new=1">新增菜品</a>
                <span class="muted"><c:out value="${sessionScope.loginUser.nickname}"/></span>
                <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
            </div>
        </div>

        <%@ include file="/WEB-INF/jsp/common/dish-editor.jsp" %>
    </main>
</div>

<script src="${ctx}/static/js/admin-dish.js" defer></script>
<script src="${ctx}/static/js/admin-drawer.js?v=20261208" defer></script>
</body>
</html>
