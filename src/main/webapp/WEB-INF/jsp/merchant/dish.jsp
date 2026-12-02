<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="菜品管理"/>
<c:set var="active" value="dishes"/>
<c:set var="dishBase" value="/merchant"/>
<%@ include file="common/header.jsp" %>

<div class="merchant-page-head">
    <div>
        <h1>菜品管理</h1>
        <p>共 ${page.total} 道菜，当前第 ${page.pageNum} / ${page.totalPages} 页，只显示本店菜品。</p>
    </div>
    <a class="btn btn-primary btn-sm" href="${ctx}/merchant/dishes?new=1">新增菜品</a>
</div>

<%@ include file="/WEB-INF/jsp/common/dish-editor.jsp" %>

<script src="${ctx}/static/js/admin-dish.js" defer></script>
<script src="${ctx}/static/js/admin-drawer.js?v=20261208" defer></script>
<%@ include file="common/footer.jsp" %>
