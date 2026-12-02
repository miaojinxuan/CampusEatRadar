<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>注册 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body class="auth-body">

<main class="auth-layout">
    <section class="auth-copy">
        <p class="eyebrow">JOIN THE RADAR</p>
        <h1>把选择<br>交给数据。</h1>
        <p>注册后可以评价、收藏、摇一摇；手机号不是必填，能少收就少收。</p>
        <ul class="feature-list">
            <li>账号只用于登录，不对外展示</li>
            <li>密码 BCrypt 加密存储</li>
            <li>评价默认先审后发</li>
        </ul>
    </section>

    <section class="auth-card">
        <div class="auth-back-row">
            <a class="auth-back" href="${ctx}/login">← 返回登录</a>
            <a class="auth-back" href="${ctx}/">回首页</a>
        </div>
        <h2>注册</h2>
        <p class="sub">创建一个学生账号。</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error" role="alert"><c:out value="${error}"/></div>
        </c:if>

        <form method="post" action="${ctx}/register" novalidate>
            <div class="form-group">
                <label class="form-label" for="username">账号</label>
                <input class="form-input" id="username" name="username" type="text"
                       value="${fn:escapeXml(username)}" autocomplete="username"
                       placeholder="4-20 位字母、数字或下划线" required>
            </div>

            <div class="form-group">
                <label class="form-label" for="nickname">昵称</label>
                <input class="form-input" id="nickname" name="nickname" type="text"
                       value="${fn:escapeXml(nickname)}" autocomplete="nickname"
                       placeholder="2-20 个字符，可留空默认用账号">
            </div>

            <div class="form-group">
                <label class="form-label" for="password">密码</label>
                <input class="form-input" id="password" name="password" type="password"
                       autocomplete="new-password" placeholder="6-32 位" required>
            </div>

            <div class="form-group">
                <label class="form-label" for="confirmPassword">确认密码</label>
                <input class="form-input" id="confirmPassword" name="confirmPassword" type="password"
                       autocomplete="new-password" placeholder="再输入一次" required>
            </div>

            <div class="form-group">
                <label class="form-label" for="adminInviteCode">邀请码（选填）</label>
                <input class="form-input" id="adminInviteCode" name="adminInviteCode" type="password"
                       autocomplete="off" maxlength="64" placeholder="管理员码或食堂商家码">
                <p class="form-help">
                    留空注册学生；管理员码注册管理员；食堂商家码注册商家，账号默认待审核，
                    管理员通过后登录并上传自己的店铺。
                </p>
            </div>

            <div class="form-actions">
                <button class="btn btn-primary" type="submit">注册</button>
            </div>
        </form>

        <p class="auth-switch">
            已有账号？<a href="${ctx}/login">去登录</a>
        </p>
    </section>
</main>

</body>
</html>
