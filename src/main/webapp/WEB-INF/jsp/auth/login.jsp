<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>登录 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body class="auth-body">

<main class="auth-layout">
    <section class="auth-copy">
        <p class="eyebrow">福工商 · 校园干饭指南</p>
        <h1>今天，<br>吃点好的。</h1>
        <p>登录后可以评价菜品、收藏档口、摇一摇决定吃什么。</p>
        <ul class="feature-list">
            <li>真实评价，不靠广告</li>
            <li>口碑榜单，贝叶斯加权</li>
            <li>摇一摇，治好选择困难</li>
        </ul>
    </section>

    <section class="auth-card">
        <a class="auth-back" href="${ctx}/">← 回首页</a>
        <h2>登录</h2>
        <p class="sub">用你的干饭账号继续。</p>

        <c:if test="${not empty error}">
            <div class="alert alert-error" role="alert"><c:out value="${error}"/></div>
        </c:if>
        <c:if test="${param.logout == '1'}">
            <div class="alert alert-success">已退出登录。</div>
        </c:if>
        <c:if test="${param.registered == '1'}">
            <div class="alert alert-success">注册成功，请登录。</div>
        </c:if>

        <form method="post" action="${ctx}/login" novalidate>
            <input type="hidden" name="redirect" value="${fn:escapeXml(redirect)}">

            <div class="form-group">
                <label class="form-label" for="username">账号</label>
                <input class="form-input" id="username" name="username" type="text"
                       value="${fn:escapeXml(username)}" autocomplete="username"
                       placeholder="4-20 位字母、数字或下划线" required>
            </div>

            <div class="form-group">
                <label class="form-label" for="password">密码</label>
                <input class="form-input" id="password" name="password" type="password"
                       autocomplete="current-password" placeholder="请输入密码" required>
            </div>

            <c:if test="${captchaEnabled}">
                <div class="form-group">
                    <label class="form-label" for="captcha">验证码</label>
                    <div class="captcha-row">
                        <input class="form-input" id="captcha" name="captcha" type="text"
                               autocomplete="off" placeholder="输入右侧字符" required>
                        <img class="captcha-img" data-captcha-img
                             data-src="${ctx}/api/captcha" src="${ctx}/api/captcha"
                             alt="验证码，点击刷新">
                    </div>
                    <p class="form-help">看不清？点图片换一张。</p>
                </div>
            </c:if>

            <div class="form-group">
                <label class="remember-row" for="rememberMe">
                    <input id="rememberMe" name="rememberMe" type="checkbox" value="1"
                           ${rememberMe ? 'checked' : ''}>
                    <span>7 天内免登录</span>
                </label>
                <p class="form-help">在公共电脑上请勿勾选。</p>
            </div>

            <div class="form-actions">
                <button class="btn btn-primary" type="submit">登录</button>
            </div>
        </form>

        <p class="auth-switch">
            还没有账号？<a href="${ctx}/register">注册一个</a>
        </p>
    </section>
</main>

<script src="${ctx}/static/js/auth.js" defer></script>
</body>
</html>
