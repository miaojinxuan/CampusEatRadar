<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>菜品管理 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <link rel="stylesheet" href="${ctx}/static/css/admin.css">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="dishes"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>菜品管理</h1>
                <p class="muted">
                    共 ${page.total} 道菜，当前第 ${page.pageNum} / ${page.totalPages} 页。
                    <c:if test="${isStall}">只显示你档口的菜品。</c:if>
                </p>
            </div>
            <div>
                <span class="muted"><c:out value="${sessionScope.loginUser.nickname}"/></span>
                <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
            </div>
        </div>

        <c:if test="${not empty message}">
            <div class="alert alert-success"><c:out value="${message}"/></div>
        </c:if>
        <c:if test="${not empty error}">
            <div class="alert alert-error"><c:out value="${error}"/></div>
        </c:if>

        <div class="admin-dish-grid">
            <section class="admin-card">
                <h2 class="card-title">
                    <c:choose>
                        <c:when test="${empty form.id}">新增菜品</c:when>
                        <c:otherwise>编辑 #${form.id}</c:otherwise>
                    </c:choose>
                </h2>

                <form id="dishForm" method="post" action="${ctx}/admin/dish/save"
                      data-ctx="${ctx}" enctype="application/x-www-form-urlencoded">
                    <c:if test="${not empty form.id}">
                        <input type="hidden" name="id" value="${form.id}">
                    </c:if>

                    <div class="form-group">
                        <label class="form-label" for="name">菜名</label>
                        <input class="form-input" id="name" name="name" type="text" maxlength="60" required
                               value="${fn:escapeXml(form.name)}" placeholder="如 香菇滑鸡饭">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="stallId">档口</label>
                        <select class="form-select" id="stallId" name="stallId" required>
                            <option value="">请选择档口</option>
                            <c:forEach items="${stalls}" var="stall">
                                <option value="${stall.id}" <c:if test="${form.stallId == stall.id}">selected</c:if>>
                                    <c:out value="${stall.canteenName} · ${stall.floorNo}F · ${stall.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="price">价格（元）</label>
                            <input class="form-input" id="price" name="price" type="number" step="0.01" min="0.01"
                                   max="9999" required value="${form.price}">
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="status">状态</label>
                            <select class="form-select" id="status" name="status">
                                <c:forEach items="${dishStatuses}" var="item">
                                    <option value="${item.code}" <c:if test="${form.status == item.code}">selected</c:if>>${item.desc}</option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="form-row form-row-3">
                        <div class="form-group">
                            <label class="form-label" for="mealType">餐次</label>
                            <select class="form-select" id="mealType" name="mealType">
                                <c:forEach items="${mealTypes}" var="item">
                                    <option value="${item.code}" <c:if test="${form.mealType == item.code}">selected</c:if>>${item.desc}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="meatType">荤素</label>
                            <select class="form-select" id="meatType" name="meatType">
                                <c:forEach items="${meatTypes}" var="item">
                                    <option value="${item.code}" <c:if test="${form.meatType == item.code}">selected</c:if>>${item.desc}</option>
                                </c:forEach>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="spicyLevel">辣度</label>
                            <select class="form-select" id="spicyLevel" name="spicyLevel">
                                <c:forEach items="${spicyLevels}" var="item">
                                    <option value="${item.code}" <c:if test="${form.spicyLevel == item.code}">selected</c:if>>${item.desc}</option>
                                </c:forEach>
                            </select>
                        </div>
                    </div>

                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="kcalMin">热量下限</label>
                            <input class="form-input" id="kcalMin" name="kcalMin" type="number" min="0" max="5000"
                                   value="${form.kcalMin}" placeholder="千卡">
                        </div>
                        <div class="form-group">
                            <label class="form-label" for="kcalMax">热量上限</label>
                            <input class="form-input" id="kcalMax" name="kcalMax" type="number" min="0" max="5000"
                                   value="${form.kcalMax}" placeholder="千卡">
                        </div>
                    </div>

                    <div class="form-group">
                        <label class="form-label">标签（可多选）</label>
                        <c:forEach items="${allTags}" var="tag">
                            <label class="tag-check">
                                <input type="checkbox" name="tagIds" value="${tag.id}"
                                       ${form.hasTag(tag.id) ? 'checked' : ''}>
                                <span>#<c:out value="${tag.name}"/></span>
                            </label>
                        </c:forEach>
                        <p class="form-help">勾选后保存会整体替换标签关联，并同步下面的标签串；不勾选则保留原有关联。</p>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="tags">自定义标签串</label>
                        <input class="form-input" id="tags" name="tags" type="text" maxlength="120"
                               value="${fn:escapeXml(form.tags)}" placeholder="逗号分隔：下饭,量大">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="allergen">过敏原</label>
                        <input class="form-input" id="allergen" name="allergen" type="text" maxlength="120"
                               value="${fn:escapeXml(form.allergen)}" placeholder="花生,海鲜（没有就留空）">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="imageFile">主图</label>
                        <input type="hidden" id="imageUrl" name="imageUrl" value="${fn:escapeXml(form.imageUrl)}">
                        <input class="form-input" id="imageFile" type="file" accept="image/jpeg,image/png">
                        <p class="form-help">JPG/PNG，最大 5MB；上传后会自动去 EXIF 并压缩到 1600px 内。</p>
                        <span id="uploadStatus" class="form-help"></span>
                        <img id="imagePreview" class="thumb-preview <c:if test='${empty form.imageUrl}'>hidden</c:if>"
                             src="${ctx}${form.imageUrl}" alt="主图预览">
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="description">描述</label>
                        <textarea class="form-input form-textarea" id="description" name="description"
                                  maxlength="300" rows="3" placeholder="一句话说清分量、口味"><c:out value="${form.description}"/></textarea>
                    </div>

                    <div class="form-actions form-actions-row">
                        <button class="btn btn-primary btn-sm" type="submit">保存</button>
                        <c:if test="${not empty form.id}">
                            <a class="btn btn-ghost btn-sm" href="${ctx}/admin/dishes">取消编辑</a>
                        </c:if>
                    </div>
                </form>
            </section>

            <section class="admin-card">
                <form class="admin-filter admin-filter-3" method="get" action="${ctx}/admin/dishes">
                    <div class="form-group">
                        <label class="form-label" for="keyword">关键词</label>
                        <input class="form-input" id="keyword" name="keyword" type="text"
                               value="${fn:escapeXml(query.keyword)}" placeholder="菜名或标签">
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="filterCanteen">食堂</label>
                        <select class="form-select" id="filterCanteen" name="canteenId"
                                <c:if test="${isStall}">disabled</c:if>>
                            <c:if test="${!isStall}">
                                <option value="">全部食堂</option>
                            </c:if>
                            <c:forEach items="${canteens}" var="canteen">
                                <option value="${canteen.id}" <c:if test="${query.canteenId == canteen.id}">selected</c:if>>
                                    <c:out value="${canteen.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="filterStatus">状态</label>
                        <select class="form-select" id="filterStatus" name="status">
                            <option value="">全部状态</option>
                            <c:forEach items="${dishStatuses}" var="item">
                                <option value="${item.code}" <c:if test="${query.status == item.code}">selected</c:if>>${item.desc}</option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <button class="btn btn-primary btn-sm" type="submit">筛选</button>
                        <a class="btn btn-ghost btn-sm" href="${ctx}/admin/dishes">重置</a>
                    </div>
                </form>

                <c:choose>
                    <c:when test="${empty page.list}">
                        <div class="empty-state">没有匹配的菜品，换个关键词试试。</div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-scroll">
                            <table class="admin-table">
                                <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>图</th>
                                    <th>菜名</th>
                                    <th>档口</th>
                                    <th>价格</th>
                                    <th>餐次</th>
                                    <th>辣度</th>
                                    <th>评分</th>
                                    <th>状态</th>
                                    <th>操作</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${page.list}" var="dish">
                                    <tr>
                                        <td>${dish.id}</td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not empty dish.imageUrl}">
                                                    <img class="table-thumb" src="${ctx}${dish.imageUrl}" alt="">
                                                </c:when>
                                                <c:otherwise><span class="table-thumb table-thumb-empty">无</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td><c:out value="${dish.name}"/></td>
                                        <td><c:out value="${dish.canteenName}"/> · ${dish.floorNo}F · <c:out value="${dish.stallName}"/></td>
                                        <td>&yen;${dish.price}</td>
                                        <td><c:out value="${dish.mealTypeDesc}"/></td>
                                        <td><c:out value="${dish.spicyDesc}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${empty dish.avgScore}">—</c:when>
                                                <c:otherwise>${dish.avgScore}（${dish.scoreCnt}）</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${dish.status == 1}"><span class="status status-ok">上架</span></c:when>
                                                <c:when test="${dish.status == 2}"><span class="status status-pending">售罄</span></c:when>
                                                <c:otherwise><span class="status status-danger">下架</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="actions">
                                            <a class="btn btn-ghost btn-sm" href="${ctx}/admin/dishes?editId=${dish.id}">编辑</a>
                                            <c:if test="${dish.status != 2}">
                                                <form method="post" action="${ctx}/admin/dish/${dish.id}/status">
                                                    <input type="hidden" name="status" value="2">
                                                    <button class="btn btn-ghost btn-sm" type="submit">售罄</button>
                                                </form>
                                            </c:if>
                                            <c:if test="${dish.status != 1}">
                                                <form method="post" action="${ctx}/admin/dish/${dish.id}/status">
                                                    <input type="hidden" name="status" value="1">
                                                    <button class="btn btn-primary btn-sm" type="submit">上架</button>
                                                </form>
                                            </c:if>
                                            <c:if test="${dish.status != 0}">
                                                <form method="post" action="${ctx}/admin/dish/${dish.id}/status">
                                                    <input type="hidden" name="status" value="0">
                                                    <button class="btn btn-ghost btn-sm" type="submit">下架</button>
                                                </form>
                                            </c:if>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>

                        <c:if test="${page.totalPages > 1}">
                            <c:url var="prevUrl" value="/admin/dishes">
                                <c:param name="pageNum" value="${page.pageNum - 1}"/>
                                <c:if test="${not empty query.keyword}"><c:param name="keyword" value="${query.keyword}"/></c:if>
                                <c:if test="${not empty query.canteenId}"><c:param name="canteenId" value="${query.canteenId}"/></c:if>
                                <c:if test="${not empty query.status}"><c:param name="status" value="${query.status}"/></c:if>
                            </c:url>
                            <c:url var="nextUrl" value="/admin/dishes">
                                <c:param name="pageNum" value="${page.pageNum + 1}"/>
                                <c:if test="${not empty query.keyword}"><c:param name="keyword" value="${query.keyword}"/></c:if>
                                <c:if test="${not empty query.canteenId}"><c:param name="canteenId" value="${query.canteenId}"/></c:if>
                                <c:if test="${not empty query.status}"><c:param name="status" value="${query.status}"/></c:if>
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
            </section>
        </div>
    </main>
</div>

<script src="${ctx}/static/js/admin-dish.js" defer></script>
</body>
</html>
