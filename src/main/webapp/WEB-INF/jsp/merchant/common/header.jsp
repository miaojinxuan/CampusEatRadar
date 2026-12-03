<%-- 商家工作台公共头部：独立侧边栏 + 顶栏，不复用消费者导航。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="merchantPageTitle" value="${empty pageTitle ? '商家工作台' : pageTitle}"/>
<c:set var="merchantActive" value="${empty active ? '' : active}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${merchantPageTitle} · 商家工作台</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261213">
    <link rel="stylesheet" href="${ctx}/static/css/merchant.css?v=20261208">
    <link rel="stylesheet" href="${ctx}/static/css/highlight.css?v=20261212">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body class="merchant-body">
<div class="merchant-shell">
    <aside class="merchant-sidebar">
        <a class="merchant-brand" href="${ctx}/merchant/dashboard">
            <span class="brand-mark">干</span>
            <span>干饭雷达<small>商家工作台</small></span>
        </a>
        <nav aria-label="商家导航">
            <ul class="merchant-menu">
                <li>
                    <a class="${merchantActive == 'dashboard' ? 'active' : ''}"
                       href="${ctx}/merchant/dashboard">经营概览</a>
                </li>
                <li>
                    <a class="${merchantActive == 'stall' ? 'active' : ''}"
                       href="${ctx}/merchant/stall">店铺资料</a>
                </li>
                <li>
                    <a class="${merchantActive == 'dishes' ? 'active' : ''}"
                       href="${ctx}/merchant/dishes">菜品管理</a>
                </li>
                <li>
                    <a class="${merchantActive == 'notices' ? 'active' : ''}"
                       href="${ctx}/merchant/notices">通知中心</a>
                </li>
            </ul>
        </nav>
        <div class="merchant-sidebar-foot">
            <a href="${ctx}/">返回平台首页</a>
            <a href="${ctx}/logout">退出登录</a>
        </div>
    </aside>

    <div class="merchant-main-wrap">
        <header class="merchant-topbar">
            <div style="display:flex;align-items:center;gap:10px;">
                <button class="merchant-menu-btn" id="merchantMenuBtn" type="button" aria-label="打开菜单">菜单</button>
                <span class="merchant-topbar-title">${merchantPageTitle}</span>
            </div>
            <div class="merchant-topbar-actions">
                <span><c:out value="${sessionScope.loginUser.nickname}"/></span>
                <a href="${ctx}/">查看前台</a>
                <a href="${ctx}/logout">退出</a>
            </div>
        </header>
        <main class="merchant-main">
