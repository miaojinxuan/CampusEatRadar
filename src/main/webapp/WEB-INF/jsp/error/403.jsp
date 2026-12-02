<%@ page contentType="text/html;charset=UTF-8" language="java" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>没有权限</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body>
<main class="shell shell-center">
    <p class="code">403</p>
    <h1>这里不让你进</h1>
    <p class="muted">当前账号没有访问这个页面的权限。需要管理员账号，或者回到学生端。</p>
    <a class="btn btn-primary" href="${pageContext.request.contextPath}/">回首页</a>
</main>
</body>
</html>
