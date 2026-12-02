<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<c:set var="tagOptions" value="好吃,分量足,性价比高,出餐快,偏咸,偏油,偏辣,排队久"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>评价 <c:out value="${dish.name}"/> · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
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
            <a href="${ctx}/review/mine">我的评价</a>
        </nav>
        <div class="nav-actions">
            <c:if test="${sessionScope.loginUser.role == 'STALL'}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/merchant/dashboard">商家工作台</a>
            </c:if>
            <c:if test="${sessionScope.loginUser.role == 'ADMIN'}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/admin/dashboard">管理后台</a>
            </c:if>
            <c:if test="${empty sessionScope.loginUser}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/login?redirect=/merchant/dashboard">商家入口</a>
            </c:if>

            <a class="btn btn-ghost btn-sm" href="${ctx}/user/center"><c:out value="${sessionScope.loginUser.nickname}"/></a>
            <a class="btn btn-primary btn-sm" href="${ctx}/logout">退出</a>
        </div>
    </div>
</header>

<main class="container review-page">
    <a class="back-link" href="${ctx}/dish/${dish.id}">&larr; 返回菜品</a>

    <section class="review-card">
        <div class="review-dish-head">
            <div>
                <p class="eyebrow">
                    <c:out value="${dish.canteenName}"/> · ${dish.floorNo}F · <c:out value="${dish.stallName}"/>
                </p>
                <h1><c:out value="${dish.name}"/></h1>
            </div>
            <span class="detail-price-sm">&yen;${dish.price}</span>
        </div>

        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <form id="reviewForm" class="review-form" method="post" action="${ctx}/review"
              data-ctx="${ctx}">
            <input type="hidden" name="dishId" value="${dish.id}">

            <div class="form-group">
                <label class="form-label">总评</label>
                <div class="stars-input" role="radiogroup" aria-label="总评星级">
                    <c:forEach var="i" begin="1" end="5">
                        <c:set var="score" value="${6 - i}"/>
                        <input type="radio" id="star-${score}" name="scoreOverall" value="${score}"
                               <c:if test="${form.scoreOverall == score}">checked</c:if> required>
                        <label for="star-${score}" title="${score} 星">★</label>
                    </c:forEach>
                </div>
                <p class="form-help">点击星星打分，1 星最差，5 星最好。</p>
            </div>

            <div class="form-row form-row-4">
                <div class="form-group">
                    <label class="form-label" for="scoreTaste">口味（选填）</label>
                    <select class="form-select" id="scoreTaste" name="scoreTaste">
                        <option value="">不填</option>
                        <c:forEach begin="1" end="5" var="i">
                            <option value="${i}" <c:if test="${form.scoreTaste == i}">selected</c:if>>${i} 星</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label" for="scorePortion">分量（选填）</label>
                    <select class="form-select" id="scorePortion" name="scorePortion">
                        <option value="">不填</option>
                        <c:forEach begin="1" end="5" var="i">
                            <option value="${i}" <c:if test="${form.scorePortion == i}">selected</c:if>>${i} 星</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label" for="scoreValue">性价比（选填）</label>
                    <select class="form-select" id="scoreValue" name="scoreValue">
                        <option value="">不填</option>
                        <c:forEach begin="1" end="5" var="i">
                            <option value="${i}" <c:if test="${form.scoreValue == i}">selected</c:if>>${i} 星</option>
                        </c:forEach>
                    </select>
                </div>
                <div class="form-group">
                    <label class="form-label" for="scoreHygiene">卫生（选填）</label>
                    <select class="form-select" id="scoreHygiene" name="scoreHygiene">
                        <option value="">不填</option>
                        <c:forEach begin="1" end="5" var="i">
                            <option value="${i}" <c:if test="${form.scoreHygiene == i}">selected</c:if>>${i} 星</option>
                        </c:forEach>
                    </select>
                </div>
            </div>

            <div class="form-group">
                <label class="form-label">快捷标签（多选）</label>
                <div class="tag-options">
                    <c:forEach items="${fn:split(tagOptions, ',')}" var="tag">
                        <label class="tag-option">
                            <input type="checkbox" class="tag-check" value="${tag}"
                                   <c:if test="${not empty form.tags and fn:contains(form.tags, tag)}">checked</c:if>>
                            <span><c:out value="${tag}"/></span>
                        </label>
                    </c:forEach>
                </div>
                <input type="hidden" id="tags" name="tags" value="${fn:escapeXml(form.tags)}">
            </div>

            <div class="form-group">
                <label class="form-label" for="content">说点什么</label>
                <textarea class="form-input form-textarea" id="content" name="content"
                          maxlength="500" rows="4"
                          placeholder="分量、口味、性价比，写下来帮到下一位干饭人"><c:out value="${form.content}"/></textarea>
                <p class="form-help">最多 500 字；手机号、身份证号会在展示时自动打码。</p>
            </div>

            <div class="form-group">
                <label class="form-label" for="imageFile">配图（选填，最多 3 张）</label>
                <input class="image-file-input" id="imageFile" type="file"
                       accept="image/jpeg,image/png" multiple>
                <label class="image-upload-btn" id="imageUploadBtn" for="imageFile">
                    <span class="image-upload-icon" aria-hidden="true">+</span>
                    <span class="image-upload-copy">
                        <strong id="imageUploadTitle">选择图片</strong>
                        <small>JPG / PNG · 单张不超过 5MB</small>
                    </span>
                    <span class="image-upload-arrow" aria-hidden="true">›</span>
                </label>
                <input type="hidden" id="imageUrls" name="imageUrls" value="${fn:escapeXml(form.imageUrls)}">
                <p class="form-help" id="uploadStatus" aria-live="polite">最多 3 张，提交后一起送审。</p>
                <div class="review-images" id="imagePreviewList">
                    <c:if test="${not empty form.imageUrls}">
                        <c:forEach items="${fn:split(form.imageUrls, ',')}" var="img">
                            <c:if test="${not empty fn:trim(img)}">
                                <img src="${ctx}${fn:trim(img)}" alt="已上传图片">
                            </c:if>
                        </c:forEach>
                    </c:if>
                </div>
            </div>

            <label class="check-line">
                <input type="checkbox" name="isAnon" value="1" <c:if test="${form.isAnon == 1}">checked</c:if>>
                匿名展示（别人只会看到「匿名同学」）
            </label>

            <div class="form-actions form-actions-row">
                <button class="btn review-action-primary" type="submit">提交评价</button>
                <a class="btn review-action-secondary" href="${ctx}/dish/${dish.id}">取消</a>
            </div>
            <p class="form-help">提交后进入审核队列，通过后才会出现在菜品详情页。</p>
        </form>
    </section>
</main>

<script src="${ctx}/static/js/review.js" defer></script>
</body>
</html>
