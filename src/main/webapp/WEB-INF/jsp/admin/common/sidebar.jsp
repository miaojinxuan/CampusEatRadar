<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="active" value="${param.active}"/>
<aside class="admin-sidebar">
    <div class="admin-brand">
        <span class="brand-mark">干</span>
        <span>干饭雷达<small>后台</small></span>
    </div>
    <nav>
        <ul class="admin-menu">
            <li>
                <a class="${active == 'dashboard' ? 'active' : ''}" href="${ctx}/admin/dashboard">
                    Dashboard
                </a>
            </li>
            <li>
                <a class="${active == 'dishes' ? 'active' : ''}" href="${ctx}/admin/dishes">菜品管理</a>
            </li>
            <li>
                <a class="${active == 'stalls' ? 'active' : ''}" href="${ctx}/admin/stalls">档口管理</a>
            </li>
            <li>
                <a class="${active == 'reviews' ? 'active' : ''}" href="${ctx}/admin/reviews">
                    评价审核
                    <c:if test="${not empty dashboard and dashboard.pendingReview > 0}">
                        <span class="menu-badge">${dashboard.pendingReview}</span>
                    </c:if>
                </a>
            </li>
            <li>
                <a class="${active == 'users' ? 'active' : ''}" href="${ctx}/admin/users">用户管理</a>
            </li>
            <li>
                <a class="${active == 'reports' ? 'active' : ''}" href="${ctx}/admin/reports">
                    举报处理
                    <c:if test="${not empty dashboard and dashboard.pendingReport > 0}">
                        <span class="menu-badge">${dashboard.pendingReport}</span>
                    </c:if>
                </a>
            </li>
            <li>
                <a class="${active == 'appeals' ? 'active' : ''}" href="${ctx}/admin/reports?tab=appeal">
                    申诉处理
                    <c:if test="${not empty dashboard and dashboard.pendingAppeal > 0}">
                        <span class="menu-badge">${dashboard.pendingAppeal}</span>
                    </c:if>
                </a>
            </li>
            <li>
                <a class="${active == 'spots' ? 'active' : ''}" href="${ctx}/admin/spots">
                    宝藏审核
                    <c:if test="${not empty dashboard and dashboard.pendingSpot > 0}">
                        <span class="menu-badge">${dashboard.pendingSpot}</span>
                    </c:if>
                </a>
            </li>
            <li>
                <a class="${active == 'nutrition' ? 'active' : ''}" href="${ctx}/admin/nutrition">
                    营养管理
                    <c:if test="${not empty dashboard and dashboard.nutritionMissing > 0}">
                        <span class="menu-badge">${dashboard.nutritionMissing}</span>
                    </c:if>
                </a>
            </li>
            <li>
                <a class="${active == 'buddy' ? 'active' : ''}" href="${ctx}/admin/buddy">
                    饭搭子审核
                    <c:if test="${not empty dashboard and dashboard.pendingBuddy > 0}">
                        <span class="menu-badge">${dashboard.pendingBuddy}</span>
                    </c:if>
                </a>
            </li>
            <li>
                <a class="${active == 'bottle' ? 'active' : ''}" href="${ctx}/admin/bottle">
                    漂流瓶审核
                </a>
            </li>
            <li>
                <a class="${active == 'tags' ? 'active' : ''}" href="${ctx}/admin/tags">
                    标签管理
                    <c:if test="${not empty dashboard and dashboard.pendingTag > 0}">
                        <span class="menu-badge">${dashboard.pendingTag}</span>
                    </c:if>
                </a>
            </li>
            <li>
                <a class="${active == 'notices' ? 'active' : ''}" href="${ctx}/admin/notices">公告管理</a>
            </li>
            <li>
                <a class="${active == 'invite' ? 'active' : ''}" href="${ctx}/admin/invite">邀请码</a>
            </li>
        </ul>
    </nav>
    <div class="admin-sidebar-foot">
        <a class="btn btn-ghost btn-sm" href="${ctx}/">← 返回前台首页</a>
    </div>
</aside>
