<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>菜品 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css?v=20261202">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
</head>
<body data-ctx="${ctx}">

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
            <a href="${ctx}/pick">摇一摇</a>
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

<main class="container list-page">
    <div class="list-head">
        <div>
            <p class="eyebrow">MENU</p>
            <h1>今天吃什么</h1>
            <p class="muted">按食堂、档口、餐次和价格筛，评分按贝叶斯加权排序，不会被一条五星刷屏。</p>
        </div>
        <p class="result-count">共 <strong>${page.total}</strong> 道菜</p>
    </div>

    <form class="filter-bar" method="get" action="${ctx}/dishes">
        <div class="filter-item filter-keyword">
            <label class="form-label" for="keyword">关键词</label>
            <input class="form-input" id="keyword" name="keyword" type="text"
                   value="${fn:escapeXml(query.keyword)}" placeholder="菜名或标签">
        </div>
        <div class="filter-item">
            <label class="form-label" for="canteenId">食堂</label>
            <select class="form-select" id="canteenId" name="canteenId">
                <option value="">全部食堂</option>
                <c:forEach items="${canteens}" var="canteen">
                    <option value="${canteen.id}" <c:if test="${query.canteenId == canteen.id}">selected</c:if>>
                        <c:out value="${canteen.name}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="filter-item">
            <label class="form-label" for="stallId">档口</label>
            <select class="form-select" id="stallId" name="stallId">
                <option value="">全部档口</option>
                <c:forEach items="${stalls}" var="stall">
                    <option value="${stall.id}" data-canteen="${stall.canteenId}"
                            <c:if test="${query.stallId == stall.id}">selected</c:if>>
                        <c:out value="${stall.canteenName} · ${stall.floorNo}F · ${stall.name}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="filter-item">
            <label class="form-label" for="mealType">餐次</label>
            <select class="form-select" id="mealType" name="mealType">
                <option value="">全部餐次</option>
                <c:forEach items="${mealTypes}" var="meal">
                    <option value="${meal.code}" <c:if test="${query.mealType == meal.code}">selected</c:if>>${meal.desc}</option>
                </c:forEach>
            </select>
        </div>
        <div class="filter-item">
            <label class="form-label" for="meatType">荤素</label>
            <select class="form-select" id="meatType" name="meatType">
                <option value="">不限</option>
                <c:forEach items="${meatTypes}" var="meat">
                    <option value="${meat.code}" <c:if test="${query.meatType == meat.code}">selected</c:if>>${meat.desc}</option>
                </c:forEach>
            </select>
        </div>
        <div class="filter-item">
            <label class="form-label" for="tagId">标签</label>
            <select class="form-select" id="tagId" name="tagId">
                <option value="">全部标签</option>
                <c:forEach items="${allTags}" var="tag">
                    <option value="${tag.id}" <c:if test="${query.tagId == tag.id}">selected</c:if>>
                        <c:out value="${tag.scopeDesc} · ${tag.name}"/>
                    </option>
                </c:forEach>
            </select>
        </div>
        <div class="filter-item">
            <label class="form-label" for="maxPrice">价格上限</label>
            <select class="form-select" id="maxPrice" name="maxPrice">
                <option value="">不限</option>
                <option value="8" <c:if test="${query.maxPrice == 8}">selected</c:if>>&le; 8 元</option>
                <option value="12" <c:if test="${query.maxPrice == 12}">selected</c:if>>&le; 12 元</option>
                <option value="15" <c:if test="${query.maxPrice == 15}">selected</c:if>>&le; 15 元</option>
                <option value="20" <c:if test="${query.maxPrice == 20}">selected</c:if>>&le; 20 元</option>
            </select>
        </div>
        <div class="filter-item">
            <label class="form-label" for="sort">排序</label>
            <select class="form-select" id="sort" name="sort">
                <option value="score" <c:if test="${query.sort == 'score' or empty query.sort}">selected</c:if>>口碑优先</option>
                <option value="priceAsc" <c:if test="${query.sort == 'priceAsc'}">selected</c:if>>价格从低到高</option>
                <option value="priceDesc" <c:if test="${query.sort == 'priceDesc'}">selected</c:if>>价格从高到低</option>
                <option value="new" <c:if test="${query.sort == 'new'}">selected</c:if>>最新上架</option>
            </select>
        </div>
        <div class="filter-item filter-check">
            <label class="check-line">
                <input type="checkbox" name="noSpicy" value="true"
                       <c:if test="${query.noSpicy}">checked</c:if>>
                <span>只看不辣</span>
            </label>
        </div>
        <div class="filter-item filter-submit">
            <button class="btn btn-primary btn-sm" type="submit">筛选</button>
            <a class="btn btn-ghost btn-sm" href="${ctx}/dishes">重置</a>
        </div>
    </form>

    <c:choose>
        <c:when test="${empty page.list}">
            <div class="empty-state">
                <p>没有符合条件的菜。</p>
                <p class="muted">把价格上限调高一点，或者去掉“只看不辣”。</p>
                <p><a class="btn btn-ghost btn-sm" href="${ctx}/spots">去校外宝藏看看</a></p>
            </div>
        </c:when>
        <c:otherwise>
            <div class="dish-grid">
                <c:forEach items="${page.list}" var="dish">
                    <div class="dish-card-wrap">
                        <a class="dish-card" href="${ctx}/dish/${dish.id}">
                            <div class="dish-thumb">
                                <c:choose>
                                    <c:when test="${not empty dish.imageUrl}">
                                        <img src="${ctx}${dish.imageUrl}" alt="${fn:escapeXml(dish.name)}" loading="lazy">
                                    </c:when>
                                    <c:otherwise>
                                        <span class="thumb-char">${fn:substring(dish.name, 0, 1)}</span>
                                    </c:otherwise>
                                </c:choose>
                                <c:if test="${dish.status == 2}">
                                    <span class="soldout soldout-left">售罄</span>
                                </c:if>
                            </div>
                            <div class="dish-body">
                                <div class="dish-title">
                                    <h3><c:out value="${dish.name}"/></h3>
                                    <span class="price">&yen;${dish.price}</span>
                                </div>
                                <p class="dish-loc">
                                    <c:out value="${dish.canteenName}"/> · ${dish.floorNo}F · <c:out value="${dish.stallName}"/>
                                </p>
                                <div class="chip-row">
                                    <c:if test="${dish.spicyLevel > 0}">
                                        <span class="chip chip-spicy"><c:out value="${dish.spicyDesc}"/></span>
                                    </c:if>
                                    <span class="chip"><c:out value="${dish.mealTypeDesc}"/></span>
                                    <c:forEach items="${fn:split(dish.tags, ',')}" var="tag">
                                        <c:if test="${not empty fn:trim(tag)}">
                                            <span class="chip"><c:out value="${fn:trim(tag)}"/></span>
                                        </c:if>
                                    </c:forEach>
                                </div>
                                <div class="dish-score">
                                    <c:choose>
                                        <c:when test="${empty dish.avgScore}">
                                            <span class="muted">还没有评价</span>
                                        </c:when>
                                        <c:otherwise>
                                            <strong>${dish.avgScore}</strong>
                                            <span class="muted">${dish.scoreCnt} 条评价</span>
                                        </c:otherwise>
                                    </c:choose>
                                </div>
                            </div>
                        </a>
                        <c:choose>
                            <c:when test="${not empty sessionScope.loginUser}">
                                <button class="card-fav${dish.favorited ? ' is-on' : ''}" type="button"
                                        data-dish-id="${dish.id}" data-ctx="${ctx}"
                                        data-fav="${dish.favorited ? '1' : '0'}"
                                        aria-pressed="${dish.favorited ? 'true' : 'false'}"
                                        aria-label="${dish.favorited ? '取消收藏' : '收藏'}">
                                    <span aria-hidden="true">&#9829;</span>
                                </button>
                            </c:when>
                            <c:otherwise>
                                <c:url var="loginToFav" value="/login">
                                    <c:param name="redirect" value="/dishes"/>
                                </c:url>
                                <a class="card-fav card-fav-guest" href="${loginToFav}" aria-label="登录后收藏">
                                    <span aria-hidden="true">&#9825;</span>
                                </a>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:forEach>
            </div>

            <c:if test="${page.totalPages > 1}">
                <c:url var="prevUrl" value="/dishes">
                    <c:param name="pageNum" value="${page.pageNum - 1}"/>
                    <c:if test="${not empty query.keyword}"><c:param name="keyword" value="${query.keyword}"/></c:if>
                    <c:if test="${not empty query.canteenId}"><c:param name="canteenId" value="${query.canteenId}"/></c:if>
                    <c:if test="${not empty query.stallId}"><c:param name="stallId" value="${query.stallId}"/></c:if>
                    <c:if test="${not empty query.mealType}"><c:param name="mealType" value="${query.mealType}"/></c:if>
                    <c:if test="${not empty query.meatType}"><c:param name="meatType" value="${query.meatType}"/></c:if>
                    <c:if test="${not empty query.tagId}"><c:param name="tagId" value="${query.tagId}"/></c:if>
                    <c:if test="${not empty query.maxPrice}"><c:param name="maxPrice" value="${query.maxPrice}"/></c:if>
                    <c:if test="${query.noSpicy}"><c:param name="noSpicy" value="true"/></c:if>
                    <c:if test="${not empty query.sort}"><c:param name="sort" value="${query.sort}"/></c:if>
                </c:url>
                <c:url var="nextUrl" value="/dishes">
                    <c:param name="pageNum" value="${page.pageNum + 1}"/>
                    <c:if test="${not empty query.keyword}"><c:param name="keyword" value="${query.keyword}"/></c:if>
                    <c:if test="${not empty query.canteenId}"><c:param name="canteenId" value="${query.canteenId}"/></c:if>
                    <c:if test="${not empty query.stallId}"><c:param name="stallId" value="${query.stallId}"/></c:if>
                    <c:if test="${not empty query.mealType}"><c:param name="mealType" value="${query.mealType}"/></c:if>
                    <c:if test="${not empty query.meatType}"><c:param name="meatType" value="${query.meatType}"/></c:if>
                    <c:if test="${not empty query.tagId}"><c:param name="tagId" value="${query.tagId}"/></c:if>
                    <c:if test="${not empty query.maxPrice}"><c:param name="maxPrice" value="${query.maxPrice}"/></c:if>
                    <c:if test="${query.noSpicy}"><c:param name="noSpicy" value="true"/></c:if>
                    <c:if test="${not empty query.sort}"><c:param name="sort" value="${query.sort}"/></c:if>
                </c:url>
                <div class="pagination">
                    <c:if test="${page.pageNum > 1}">
                        <a href="${prevUrl}">上一页</a>
                    </c:if>
                    <span>第 ${page.pageNum} / ${page.totalPages} 页</span>
                    <c:if test="${page.pageNum < page.totalPages}">
                        <a href="${nextUrl}">下一页</a>
                    </c:if>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 菜品模块</span>
        <span>共 ${page.total} 道菜 · 第 ${page.pageNum} 页</span>
    </div>
</footer>

<script src="${ctx}/static/js/dish.js" defer></script>
<script src="${ctx}/static/js/favorite.js?v=20261202" defer></script>
</body>
</html>
