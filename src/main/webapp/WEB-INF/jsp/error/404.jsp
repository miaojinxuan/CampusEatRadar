<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>页面没找到</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body>
<main class="shell shell-center">
    <p class="code">404</p>
    <h1>这一页没找到</h1>
    <p class="muted">可能菜品已下架，或者链接写错了。</p>
    <a class="btn" href="${pageContext.request.contextPath}/">回首页</a>
</main>
</body>
</html>
