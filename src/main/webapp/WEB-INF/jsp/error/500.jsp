<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>系统开小差了</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body>
<main class="shell shell-center">
    <p class="code">500</p>
    <h1>系统开小差了</h1>
    <c:if test="${not empty message}">
        <p class="muted"><c:out value="${message}"/></p>
    </c:if>
    <c:if test="${empty message}">
        <p class="muted">已经记录日志。稍后刷新，或者回首页看看。</p>
    </c:if>
    <a class="btn" href="${pageContext.request.contextPath}/">回首页</a>
</main>
</body>
</html>
