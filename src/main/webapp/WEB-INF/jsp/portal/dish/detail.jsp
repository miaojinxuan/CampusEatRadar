<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title><c:out value="${dish.name}"/> · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=20261202">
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
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/user/favorites">我的收藏</a>
            </c:if>
            <a href="${ctx}/ranks">榜单</a>
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/review/mine">我的评价</a>
            </c:if>
            <a href="${ctx}/pick">摇一摇</a>
            <c:if test="${not empty sessionScope.loginUser}">
                <a href="${ctx}/nutrition/today">营养</a>
            </c:if>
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

            <c:choose>
                <c:when test="${not empty sessionScope.loginUser}">
                    <a class="btn btn-ghost btn-sm" href="${ctx}/user/center">${fn:escapeXml(sessionScope.loginUser.nickname)}</a>
                    <a class="btn btn-primary btn-sm" href="${ctx}/logout">退出</a>
                </c:when>
                <c:otherwise>
                    <a class="btn btn-ghost btn-sm" href="${ctx}/login">登录</a>
                    <a class="btn btn-primary btn-sm" href="${ctx}/register">注册</a>
                </c:otherwise>
            </c:choose>
        </div>
    </div>
</header>

<main class="container detail-page">
    <a class="back-link" href="${ctx}/dishes">&larr; 返回菜品</a>

    <div class="detail-grid">
        <div class="detail-visual">
            <c:choose>
                <c:when test="${not empty dish.imageUrl}">
                    <img src="${ctx}${dish.imageUrl}" alt="${fn:escapeXml(dish.name)}">
                </c:when>
                <c:otherwise>
                    <span class="detail-char">${fn:substring(dish.name, 0, 1)}</span>
                </c:otherwise>
            </c:choose>
            <c:if test="${dish.status == 2}">
                <span class="soldout soldout-lg">今日售罄</span>
            </c:if>
        </div>

        <div class="detail-info">
            <p class="eyebrow">
                <c:out value="${dish.canteenName}"/> · ${dish.floorNo}F · <c:out value="${dish.stallName}"/>
            </p>
            <h1><c:out value="${dish.name}"/></h1>
            <p class="detail-price">&yen;${dish.price}<span><c:out value="${dish.mealTypeDesc}"/></span></p>

            <div class="score-panel">
                <div>
                    <strong><c:choose><c:when test="${empty dish.avgScore}">—</c:when><c:otherwise>${dish.avgScore}</c:otherwise></c:choose></strong>
                    <span>均分</span>
                </div>
                <div>
                    <strong><c:choose><c:when test="${empty dish.bayesScore}">—</c:when><c:otherwise>${dish.bayesScore}</c:otherwise></c:choose></strong>
                    <span>口碑分</span>
                </div>
                <div>
                    <strong>${dish.scoreCnt}</strong>
                    <span>条评价</span>
                </div>
            </div>

            <p class="detail-desc">
                <c:choose>
                    <c:when test="${empty dish.description}">这道菜还没有描述，等你来补。</c:when>
                    <c:otherwise><c:out value="${dish.description}"/></c:otherwise>
                </c:choose>
            </p>

            <div class="chip-row">
                <span class="chip"><c:out value="${dish.meatTypeDesc}"/></span>
                <span class="chip <c:if test='${dish.spicyLevel > 0}'>chip-spicy</c:if>"><c:out value="${dish.spicyDesc}"/></span>
                <c:if test="${not empty dish.category}">
                    <span class="chip"><c:out value="${dish.category}"/></span>
                </c:if>
                <c:if test="${not empty dish.kcalMin}">
                    <span class="chip">${dish.kcalMin}-${dish.kcalMax} 千卡</span>
                </c:if>
                <c:if test="${not empty dish.allergen}">
                    <span class="chip chip-warn">含 <c:out value="${dish.allergen}"/></span>
                </c:if>
                <c:choose>
                    <c:when test="${not empty dishTags}">
                        <c:forEach items="${dishTags}" var="tag">
                            <a class="chip" href="${ctx}/dishes?tagId=${tag.id}">#<c:out value="${tag.name}"/></a>
                        </c:forEach>
                    </c:when>
                    <c:otherwise>
                        <c:forEach items="${fn:split(dish.tags, ',')}" var="tag">
                            <c:if test="${not empty fn:trim(tag)}">
                                <span class="chip"><c:out value="${fn:trim(tag)}"/></span>
                            </c:if>
                        </c:forEach>
                    </c:otherwise>
                </c:choose>
            </div>

            <section class="nutrition-card">
                <div class="nutrition-card-head">
                    <h2>营养估算</h2>
                    <span class="chip">估算值，非医学建议</span>
                </div>
                <c:choose>
                    <c:when test="${nutrition.covered}">
                        <div class="nutrition-facts">
                            <div>
                                <strong>${nutrition.caloriesKcal}</strong>
                                <span>千卡 / 份（${nutrition.servingG}g）</span>
                            </div>
                            <div>
                                <strong>${nutrition.proteinG}g</strong>
                                <span>蛋白质</span>
                            </div>
                            <div>
                                <strong>${nutrition.fatG}g</strong>
                                <span>脂肪</span>
                            </div>
                            <div>
                                <strong>${nutrition.carbsG}g</strong>
                                <span>碳水</span>
                            </div>
                        </div>
                        <p class="muted nutrition-source">
                            来源：<c:out value="${nutrition.sourceDesc}"/> · 可信度 <c:out value="${nutrition.confidenceDesc}"/>
                        </p>
                        <c:choose>
                            <c:when test="${not empty sessionScope.loginUser}">
                                <form class="nutrition-log-form" id="nutritionLogForm"
                                      data-ctx="${ctx}" data-dish-id="${dish.id}">
                                    <div class="form-group">
                                        <label class="form-label" for="nutriMealType">餐次</label>
                                        <select class="form-select" id="nutriMealType" name="mealType">
                                            <option value="1">早餐</option>
                                            <option value="2" selected>午餐</option>
                                            <option value="3">晚餐</option>
                                            <option value="4">加餐</option>
                                        </select>
                                    </div>
                                    <div class="form-group">
                                        <label class="form-label" for="nutriServings">份数</label>
                                        <select class="form-select" id="nutriServings" name="servings">
                                            <option value="0.5">半份</option>
                                            <option value="1" selected>一份</option>
                                            <option value="1.5">一份半</option>
                                            <option value="2">两份</option>
                                        </select>
                                    </div>
                                    <div class="form-group">
                                        <label class="form-label">&nbsp;</label>
                                        <button class="btn btn-primary" type="submit" id="nutritionLogBtn">记一餐</button>
                                    </div>
                                </form>
                                <p class="form-help" id="nutritionLogMsg"></p>
                            </c:when>
                            <c:otherwise>
                                <c:url var="loginToNutrition" value="/login">
                                    <c:param name="redirect" value="/nutrition/today"/>
                                </c:url>
                                <a class="btn btn-primary btn-sm" href="${loginToNutrition}">登录后记一餐</a>
                            </c:otherwise>
                        </c:choose>
                    </c:when>
                    <c:otherwise>
                        <p class="muted">这道菜还没有营养数据，暂不计入今日摄入；缺数据不会按 0 千卡处理。</p>
                        <c:if test="${sessionScope.loginUser.role == 'ADMIN'}">
                            <a class="btn btn-ghost btn-sm" href="${ctx}/admin/nutrition?editDishId=${dish.id}">去后台补录</a>
                        </c:if>
                    </c:otherwise>
                </c:choose>
            </section>

            <div class="detail-actions">
                <c:choose>
                    <c:when test="${not empty sessionScope.loginUser}">
                        <a class="btn btn-primary" href="${ctx}/review/new?dishId=${dish.id}">我要评价</a>
                        <a class="btn btn-primary" href="${ctx}/buddy/new?dishId=${dish.id}">找饭搭子一起吃</a>
                    </c:when>
                    <c:otherwise>
                        <c:url var="loginToReview" value="/login">
                            <c:param name="redirect" value="/review/new?dishId=${dish.id}"/>
                        </c:url>
                        <a class="btn btn-primary" href="${loginToReview}">登录后评价</a>
                        <c:url var="loginToBuddy" value="/login">
                            <c:param name="redirect" value="/buddy/new?dishId=${dish.id}"/>
                        </c:url>
                        <a class="btn btn-ghost" href="${loginToBuddy}">登录后找饭搭子</a>
                    </c:otherwise>
                </c:choose>
                <c:choose>
                    <c:when test="${not empty sessionScope.loginUser}">
                        <button class="btn btn-ghost fav-btn${favorited ? ' is-on' : ''}" type="button"
                                data-dish-id="${dish.id}" data-ctx="${ctx}"
                                data-fav="${favorited ? '1' : '0'}"
                                aria-pressed="${favorited ? 'true' : 'false'}">
                            <span class="fav-text">${favorited ? '已收藏' : '收藏'}</span>
                        </button>
                    </c:when>
                    <c:otherwise>
                        <c:url var="loginToFav" value="/login">
                            <c:param name="redirect" value="/dish/${dish.id}"/>
                        </c:url>
                        <a class="btn btn-ghost" href="${loginToFav}">登录后收藏</a>
                    </c:otherwise>
                </c:choose>
                <c:if test="${sessionScope.loginUser.role == 'ADMIN'
                              or (sessionScope.loginUser.role == 'STALL' and sessionScope.loginUser.stallId == dish.stallId)}">
                    <a class="btn btn-ghost" href="${ctx}/admin/dishes?editId=${dish.id}">后台编辑</a>
                </c:if>
            </div>
        </div>
    </div>

    <c:if test="${not empty similar}">
        <section class="detail-similar">
            <div class="section-head">
                <h2>相似菜品</h2>
                <p>共享标签或同档口，换一道也行。</p>
            </div>
            <div class="dish-grid">
                <c:forEach items="${similar}" var="item">
                    <a class="dish-card" href="${ctx}/dish/${item.id}">
                        <div class="dish-thumb">
                            <c:choose>
                                <c:when test="${not empty item.imageUrl}">
                                    <img src="${ctx}${item.imageUrl}" alt="${fn:escapeXml(item.name)}" loading="lazy">
                                </c:when>
                                <c:otherwise>
                                    <span class="thumb-char">${fn:substring(item.name, 0, 1)}</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                        <div class="dish-body">
                            <div class="dish-title">
                                <h3><c:out value="${item.name}"/></h3>
                                <span class="price">&yen;${item.price}</span>
                            </div>
                            <p class="dish-loc">
                                <c:out value="${item.canteenName}"/> · ${item.floorNo}F · <c:out value="${item.stallName}"/>
                            </p>
                        </div>
                    </a>
                </c:forEach>
            </div>
        </section>
    </c:if>

    <section class="detail-reviews">
        <div class="section-head">
            <h2>评价</h2>
            <p>只展示审核通过的评价，待审内容只有作者自己能看到。</p>
        </div>

        <c:choose>
            <c:when test="${empty reviews}">
                <div class="empty-state">
                    <p>还没有可展示的评价。</p>
                    <p class="muted">成为第一个评价这道菜的人吧。</p>
                </div>
            </c:when>
            <c:otherwise>
                <div class="review-list">
                    <c:forEach items="${reviews}" var="review">
                        <article class="review-item">
                            <div class="review-head">
                                <div class="review-user">
                                    <span class="avatar avatar-sm"><c:out value="${fn:substring(review.nickname, 0, 1)}"/></span>
                                    <div>
                                        <strong><c:out value="${review.nickname}"/></strong>
                                        <span class="review-time"><c:out value="${review.createTime}"/></span>
                                    </div>
                                </div>
                                <div class="review-score" aria-label="总评 ${review.scoreOverall} 星">
                                    <span class="stars">
                                        <c:forEach begin="1" end="${review.scoreOverall}">★</c:forEach>
                                        <c:forEach begin="1" end="${5 - review.scoreOverall}"><span class="star-off">★</span></c:forEach>
                                    </span>
                                    <strong>${review.scoreOverall}.0</strong>
                                </div>
                            </div>

                            <c:if test="${not empty review.content}">
                                <p class="review-content"><c:out value="${review.content}"/></p>
                            </c:if>

                            <c:if test="${not empty review.scoreTaste or not empty review.scorePortion
                                          or not empty review.scoreValue or not empty review.scoreHygiene}">
                                <p class="review-sub">
                                    <c:if test="${not empty review.scoreTaste}">口味 ${review.scoreTaste}</c:if>
                                    <c:if test="${not empty review.scorePortion}"> · 分量 ${review.scorePortion}</c:if>
                                    <c:if test="${not empty review.scoreValue}"> · 性价比 ${review.scoreValue}</c:if>
                                    <c:if test="${not empty review.scoreHygiene}"> · 卫生 ${review.scoreHygiene}</c:if>
                                </p>
                            </c:if>

                            <c:if test="${not empty review.tags}">
                                <div class="chip-row review-tags">
                                    <c:forEach items="${fn:split(review.tags, ',')}" var="tag">
                                        <c:if test="${not empty fn:trim(tag)}">
                                            <span class="chip"><c:out value="${fn:trim(tag)}"/></span>
                                        </c:if>
                                    </c:forEach>
                                </div>
                            </c:if>

                            <c:if test="${not empty review.imageUrls}">
                                <div class="review-images">
                                    <c:forEach items="${fn:split(review.imageUrls, ',')}" var="img">
                                        <c:if test="${not empty fn:trim(img)}">
                                            <img src="${ctx}${fn:trim(img)}" alt="评价图片">
                                        </c:if>
                                    </c:forEach>
                                </div>
                            </c:if>

                            <c:if test="${not empty review.replies}">
                                <div class="review-replies">
                                    <c:forEach items="${review.replies}" var="reply">
                                        <div class="reply-item">
                                            <div class="reply-head">
                                                <strong><c:out value="${reply.nickname}"/></strong>
                                                <span class="review-time"><c:out value="${reply.createTime}"/></span>
                                            </div>
                                            <p><c:out value="${reply.content}"/></p>
                                        </div>
                                    </c:forEach>
                                </div>
                            </c:if>

                            <div class="review-actions">
                                <c:if test="${not empty sessionScope.loginUser}">
                                    <button class="btn btn-ghost btn-sm useful-btn" type="button"
                                            data-id="${review.id}" data-ctx="${ctx}">
                                        有用 · <span class="useful-count">${review.usefulCnt}</span>
                                    </button>
                                </c:if>
                                <c:if test="${sessionScope.loginUser.role == 'ADMIN'
                                              or (sessionScope.loginUser.role == 'STALL' and sessionScope.loginUser.stallId == dish.stallId)}">
                                    <form class="reply-form" method="post" action="${ctx}/review/${review.id}/reply">
                                        <input type="hidden" name="dishId" value="${dish.id}">
                                        <input class="form-input" type="text" name="content" maxlength="300"
                                               required placeholder="以档口身份回复">
                                        <button class="btn btn-primary btn-sm" type="submit">回复</button>
                                    </form>
                                </c:if>
                            </div>
                        </article>
                    </c:forEach>
                </div>
            </c:otherwise>
        </c:choose>
    </section>
    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · <c:out value="${dish.canteenName}"/></span>
        <span>上架时间 ${dish.createTime}</span>
    </div>
</footer>

<script src="${ctx}/static/js/favorite.js?v=20261202" defer></script>
<script src="${ctx}/static/js/review.js" defer></script>
<script src="${ctx}/static/js/nutrition.js?v=m12" defer></script>
</body>
</html>
