<%-- 宝藏投稿：登录页；图片先由前端压缩再调 /api/upload，提交后进入待审核。 --%>
<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>投稿校外宝藏 · 福工商干饭雷达</title>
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
            <a href="${ctx}/ranks">榜单</a>
            <a href="${ctx}/pick">摇一摇</a>
            <a href="${ctx}/spots">宝藏</a>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/spots">返回列表</a>
            <a class="btn btn-ghost btn-sm" href="${ctx}/user/spots">我的投稿</a>
        </div>
    </div>
</header>

<main class="container spot-form-page">
    <div class="section-head">
        <p class="eyebrow">SUBMIT A GEM</p>
        <h1>投稿一家校外宝藏</h1>
        <p>先搜一下有没有人投过；提交后进入审核，通过后会通知你。</p>
    </div>

    <c:if test="${not empty error}">
        <div class="alert alert-error" role="alert"><c:out value="${error}"/></div>
    </c:if>

    <form id="spotForm" class="card spot-form" method="post" action="${ctx}/spot/submit"
          data-ctx="${ctx}">
        <div class="form-group">
            <label class="form-label" for="spotName">店名 / 摊位名</label>
            <input class="form-input" id="spotName" name="name" type="text" maxlength="40" required
                   value="${fn:escapeXml(form.name)}" placeholder="例如：后街炸鸡">
            <p class="form-help" id="spotSimilar" hidden></p>
        </div>

        <div class="spot-form-grid">
            <div class="form-group">
                <label class="form-label" for="spotCategory">分类</label>
                <select class="form-select" id="spotCategory" name="category">
                    <c:forEach items="${categoryLabels}" var="label" varStatus="st">
                        <c:if test="${st.index > 0}">
                            <option value="${st.index}" ${form.category == st.index ? 'selected' : ''}>
                                <c:out value="${label}"/>
                            </option>
                        </c:if>
                    </c:forEach>
                </select>
            </div>
            <div class="form-group">
                <label class="form-label" for="spotArea">区域</label>
                <select class="form-select" id="spotArea" name="areaType">
                    <c:forEach items="${areaLabels}" var="label" varStatus="st">
                        <c:if test="${st.index > 0}">
                            <option value="${st.index}" ${form.areaType == st.index ? 'selected' : ''}>
                                <c:out value="${label}"/>
                            </option>
                        </c:if>
                    </c:forEach>
                </select>
            </div>
        </div>

        <div class="form-group">
            <label class="form-label" for="spotAddress">地址</label>
            <input class="form-input" id="spotAddress" name="address" type="text" maxlength="100" required
                   value="${fn:escapeXml(form.address)}" placeholder="例如：学校东门后街 12 号">
        </div>

        <div class="spot-form-grid">
            <div class="form-group">
                <label class="form-label" for="spotLandmark">地标</label>
                <input class="form-input" id="spotLandmark" name="landmark" type="text" maxlength="80"
                       value="${fn:escapeXml(form.landmark)}" placeholder="例如：东门右转 200 米">
            </div>
            <div class="form-group">
                <label class="form-label" for="spotPrice">人均（元）</label>
                <input class="form-input" id="spotPrice" name="priceAvg" type="number" step="0.01" min="0"
                       max="9999" value="${form.priceAvg}" placeholder="例如：15">
            </div>
            <div class="form-group">
                <label class="form-label" for="spotOpenTime">营业时间</label>
                <input class="form-input" id="spotOpenTime" name="openTime" type="text" maxlength="40"
                       value="${fn:escapeXml(form.openTime)}" placeholder="例如：11:00-22:30">
            </div>
        </div>

        <div class="form-group">
            <label class="form-label" for="spotReason">推荐理由</label>
            <textarea class="form-input spot-reason-input" id="spotReason" name="reason" rows="4"
                      maxlength="300" required placeholder="至少 10 个字：招牌菜、价格、分量、排队情况……"><c:out value="${form.reason}"/></textarea>
        </div>

        <div class="form-group">
            <label class="form-label" for="spotImages">图片（最多 3 张）</label>
            <input class="form-input" id="spotImages" type="file" accept="image/jpeg,image/png" multiple>
            <input type="hidden" id="spotImageUrls" name="imageUrls" value="${fn:escapeXml(form.imageUrls)}">
            <p class="form-help" id="uploadStatus">支持 JPG/PNG，前端会先压缩；最多 3 张。</p>
            <div class="spot-upload-preview" id="spotPreview"></div>
        </div>

        <div class="form-actions">
            <button class="btn btn-primary" type="submit" id="spotSubmitBtn">提交审核</button>
            <a class="btn btn-ghost" href="${ctx}/spots">取消</a>
        </div>
        <p class="form-help">投稿会先进入待审核，管理员通过后才对外展示。请勿填写手机号等隐私信息。</p>
    </form>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 校外宝藏</span>
        <span>学生投稿 + 管理员审核</span>
    </div>
</footer>

<script src="${ctx}/static/js/image-compress.js?v=m11" defer></script>
<script src="${ctx}/static/js/spot.js?v=m11" defer></script>
<script src="${ctx}/static/js/app.js?v=m11" defer></script>
</body>
</html>
