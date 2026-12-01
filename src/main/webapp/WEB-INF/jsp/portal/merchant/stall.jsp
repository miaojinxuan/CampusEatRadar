<%-- 商家自助店铺：邀请码只限定食堂，商家在此上传/修改自己的店铺，新店铺默认停用待管理员启用。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${hasStall ? '修改店铺' : '上传店铺'} · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
</head>
<body>

<header class="site-header">
    <div class="container nav">
        <a class="brand" href="${ctx}/">
            <span class="brand-mark">干</span>
            <span>干饭雷达<small>福工商</small></span>
        </a>
        <nav class="nav-links" aria-label="主导航">
            <a href="${ctx}/">首页</a>
            <a href="${ctx}/dishes">菜品</a>
            <a href="${ctx}/ranks">榜单</a>
            <a href="${ctx}/pick">摇一摇</a>
        </nav>
        <div class="nav-actions">
            <a class="btn btn-ghost btn-sm" href="${ctx}/admin/dishes">菜品管理</a>
            <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
        </div>
    </div>
</header>

<main class="container" style="max-width:720px;padding:32px 16px 64px;">
    <div class="section-head">
        <p class="eyebrow">MERCHANT STALL</p>
        <h1>${hasStall ? '修改我的店铺' : '上传我的店铺'}</h1>
        <p>邀请码只限定食堂，具体店铺由你在这里填写；保存后需管理员启用才会在平台上线。</p>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error" role="alert"><c:out value="${error}"/></div>
    </c:if>
    <c:if test="${not empty form}">
        <c:set var="stall" value="${form}"/>
    </c:if>

    <c:choose>
        <c:when test="${empty canteen}">
            <div class="alert alert-error" role="alert">
                当前账号未绑定食堂，请联系管理员重新发放食堂邀请码。
            </div>
        </c:when>
        <c:otherwise>
            <div class="card" style="padding:20px;">
                <div class="form-group">
                    <span class="form-label">所属食堂</span>
                    <p class="form-help" style="margin-top:4px;">
                        <strong><c:out value="${canteen.name}"/></strong>
                        <c:if test="${not empty canteen.area}"> · <c:out value="${canteen.area}"/></c:if>
                        （由邀请码锁定，不能修改）
                    </p>
                </div>

                <c:if test="${hasStall}">
                    <div class="form-group">
                        <span class="form-label">当前状态</span>
                        <p class="form-help" style="margin-top:4px;">
                            <c:choose>
                                <c:when test="${stall.status == 1}">
                                    <span class="status status-ok">已上线</span>
                                    <span class="muted">修改后仍然保持上线，管理员可随时停用。</span>
                                </c:when>
                                <c:otherwise>
                                    <span class="status status-pending">待管理员启用</span>
                                    <span class="muted">启用前不会出现在前台和菜品管理中。</span>
                                </c:otherwise>
                            </c:choose>
                        </p>
                    </div>
                </c:if>

                <form method="post" action="${ctx}/merchant/stall/save">
                    <div class="form-group">
                        <label class="form-label" for="stallName">店铺名称</label>
                        <input class="form-input" id="stallName" type="text" name="name"
                               maxlength="40" required placeholder="例如：三楼川湘小炒"
                               value="${fn:escapeXml(stall.name)}">
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="stallFloor">楼层</label>
                            <input class="form-input" id="stallFloor" type="number" name="floorNo"
                                   min="1" max="20" required value="${empty stall.floorNo ? 1 : stall.floorNo}">
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="stallCategory">分类</label>
                            <select class="form-select" id="stallCategory" name="category" required>
                                <option value="盖饭" ${stall.category == '盖饭' ? 'selected' : ''}>盖饭</option>
                                <option value="面食" ${stall.category == '面食' ? 'selected' : ''}>面食</option>
                                <option value="麻辣烫" ${stall.category == '麻辣烫' ? 'selected' : ''}>麻辣烫</option>
                                <option value="小炒" ${stall.category == '小炒' ? 'selected' : ''}>小炒</option>
                                <option value="小吃" ${stall.category == '小吃' ? 'selected' : ''}>小吃</option>
                                <option value="轻食" ${stall.category == '轻食' ? 'selected' : ''}>轻食</option>
                                <option value="早餐" ${stall.category == '早餐' ? 'selected' : ''}>早餐</option>
                                <option value="饮品" ${stall.category == '饮品' ? 'selected' : ''}>饮品</option>
                                <option value="烧烤" ${stall.category == '烧烤' ? 'selected' : ''}>烧烤</option>
                                <option value="夜宵" ${stall.category == '夜宵' ? 'selected' : ''}>夜宵</option>
                                <option value="其他" ${stall.category == '其他' ? 'selected' : ''}>其他</option>
                            </select>
                        </div>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="stallDescription">店铺简介</label>
                        <textarea class="form-input form-textarea" id="stallDescription" name="description"
                                  rows="3" maxlength="200"
                                  placeholder="一句话说明主打菜品或特色"><c:out value="${stall.description}"/></textarea>
                    </div>

                    <div class="form-actions form-actions-row">
                        <button class="btn btn-primary" type="submit">${hasStall ? '保存修改' : '提交店铺'}</button>
                    </div>
                </form>
            </div>
        </c:otherwise>
    </c:choose>
</main>

</body>
</html>
