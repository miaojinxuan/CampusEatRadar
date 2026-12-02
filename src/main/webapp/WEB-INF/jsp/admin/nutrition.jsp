<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>营养管理 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="nutrition"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>营养管理</h1>
                <p class="muted">按标准一份录入；缺失营养的菜品前台不能记餐，也不会按 0 千卡计入。</p>
            </div>
            <div>
                <a class="btn btn-primary btn-sm" href="${ctx}/admin/nutrition?new=1">录入 / 导入</a>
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

        <div class="admin-kpi-grid">
            <div class="admin-kpi">
                <span>在售菜品</span>
                <strong>${coverage.total}</strong>
            </div>
            <div class="admin-kpi">
                <span>已录入营养</span>
                <strong>${coverage.covered}</strong>
            </div>
            <div class="admin-kpi">
                <span>缺失</span>
                <strong class="${coverage.missing > 0 ? 'kpi-warn' : ''}">${coverage.missing}</strong>
            </div>
            <div class="admin-kpi">
                <span>覆盖率</span>
                <strong>${coverage.percent}%</strong>
            </div>
        </div>

        <nav class="audit-tabs" aria-label="营养状态">
            <a class="${empty status ? 'active' : ''}" href="${ctx}/admin/nutrition">全部</a>
            <a class="${status == 2 ? 'active' : ''}" href="${ctx}/admin/nutrition?status=2">已审核</a>
            <a class="${status == 1 ? 'active' : ''}" href="${ctx}/admin/nutrition?status=1">待复核</a>
            <a class="${status == 0 ? 'active' : ''}" href="${ctx}/admin/nutrition?status=0">缺失</a>
        </nav>

        <div class="admin-dish-grid" data-editor-drawer
             data-auto-open="${not empty form.dishId or not empty error}">
            <div class="nutrition-admin-stack">
                <section class="admin-card">
                    <h2 class="card-title">
                        <c:choose>
                            <c:when test="${not empty form.dishId}">编辑菜品 #${form.dishId}</c:when>
                            <c:otherwise>选择菜品</c:otherwise>
                        </c:choose>
                    </h2>

                    <c:choose>
                        <c:when test="${empty form.dishId}">
                            <div class="empty-state">
                                <p>从右侧列表点「编辑」开始录入。</p>
                                <p class="muted">缺失项排在最前，优先补这些菜。</p>
                            </div>
                        </c:when>
                        <c:otherwise>
                            <form method="post" action="${ctx}/admin/nutrition/${form.dishId}/save">
                                <input type="hidden" name="dishId" value="${form.dishId}">

                                <div class="form-row">
                                    <div class="form-group">
                                        <label class="form-label" for="servingG">标准份量（克）</label>
                                        <input class="form-input" id="servingG" name="servingG" type="number"
                                               min="50" max="2000" required value="${form.servingG}">
                                    </div>
                                    <div class="form-group">
                                        <label class="form-label" for="caloriesKcal">热量（千卡）</label>
                                        <input class="form-input" id="caloriesKcal" name="caloriesKcal" type="number"
                                               min="0" max="3000" required value="${form.caloriesKcal}">
                                    </div>
                                </div>

                                <div class="form-row form-row-3">
                                    <div class="form-group">
                                        <label class="form-label" for="proteinG">蛋白质（g）</label>
                                        <input class="form-input" id="proteinG" name="proteinG" type="number"
                                               step="0.1" min="0" max="300" value="${form.proteinG}">
                                    </div>
                                    <div class="form-group">
                                        <label class="form-label" for="fatG">脂肪（g）</label>
                                        <input class="form-input" id="fatG" name="fatG" type="number"
                                               step="0.1" min="0" max="300" value="${form.fatG}">
                                    </div>
                                    <div class="form-group">
                                        <label class="form-label" for="carbsG">碳水（g）</label>
                                        <input class="form-input" id="carbsG" name="carbsG" type="number"
                                               step="0.1" min="0" max="400" value="${form.carbsG}">
                                    </div>
                                </div>

                                <div class="form-row">
                                    <div class="form-group">
                                        <label class="form-label" for="fiberG">膳食纤维（g，可选）</label>
                                        <input class="form-input" id="fiberG" name="fiberG" type="number"
                                               step="0.1" min="0" max="100" value="${form.fiberG}">
                                    </div>
                                    <div class="form-group">
                                        <label class="form-label" for="sodiumMg">钠（mg，可选）</label>
                                        <input class="form-input" id="sodiumMg" name="sodiumMg" type="number"
                                               min="0" max="10000" value="${form.sodiumMg}">
                                    </div>
                                </div>

                                <div class="form-row form-row-3">
                                    <div class="form-group">
                                        <label class="form-label" for="source">数据来源</label>
                                        <select class="form-select" id="source" name="source">
                                            <option value="1" <c:if test="${form.source == 1}">selected</c:if>>成分表/包装标签</option>
                                            <option value="2" <c:if test="${form.source == 2}">selected</c:if>>配方拆解</option>
                                            <option value="3" <c:if test="${empty form.source or form.source == 3}">selected</c:if>>同品类估算</option>
                                            <option value="4" <c:if test="${form.source == 4}">selected</c:if>>学生投稿/AI 草稿</option>
                                        </select>
                                    </div>
                                    <div class="form-group">
                                        <label class="form-label" for="confidence">可信度</label>
                                        <select class="form-select" id="confidence" name="confidence">
                                            <option value="1" <c:if test="${form.confidence == 1}">selected</c:if>>低</option>
                                            <option value="2" <c:if test="${empty form.confidence or form.confidence == 2}">selected</c:if>>中</option>
                                            <option value="3" <c:if test="${form.confidence == 3}">selected</c:if>>高</option>
                                        </select>
                                    </div>
                                    <div class="form-group">
                                        <label class="form-label" for="status">状态</label>
                                        <select class="form-select" id="status" name="status">
                                            <option value="0" <c:if test="${form.status == 0}">selected</c:if>>草稿</option>
                                            <option value="1" <c:if test="${form.status == 1}">selected</c:if>>待复核</option>
                                            <option value="2" <c:if test="${empty form.status or form.status == 2}">selected</c:if>>已审核</option>
                                        </select>
                                    </div>
                                </div>

                                <div class="form-actions form-actions-row">
                                    <button class="btn btn-primary btn-sm" type="submit">保存营养</button>
                                    <a class="btn btn-ghost btn-sm" href="${ctx}/admin/nutrition">取消编辑</a>
                                </div>
                            </form>
                        </c:otherwise>
                    </c:choose>
                </section>

                <section class="admin-card">
                    <h2 class="card-title">批量导入 CSV</h2>
                    <form method="post" action="${ctx}/admin/nutrition/import">
                        <div class="form-group">
                            <label class="form-label" for="csv">粘贴内容（首行表头可保留）</label>
                            <textarea class="form-input form-textarea" id="csv" name="csv" rows="6"
                                      placeholder="dishId,serving_g,calories,protein,fat,carbs,fiber,sodium&#10;1,450,720,32,22,98,3,980"></textarea>
                            <p class="form-help">8 列，最多 200 行；已存在的菜品会覆盖营养值，但保留原来源与状态。</p>
                        </div>
                        <div class="form-actions form-actions-row">
                            <button class="btn btn-primary btn-sm" type="submit">开始导入</button>
                        </div>
                    </form>
                </section>
            </div>

            <section class="admin-card">
                <div class="admin-card-head">
                    <h2>菜品营养列表</h2>
                    <span class="muted">共 ${fn:length(rows)} 条</span>
                </div>

                <c:choose>
                    <c:when test="${empty rows}">
                        <div class="empty-state">当前筛选下没有菜品。</div>
                    </c:when>
                    <c:otherwise>
                        <div class="table-scroll">
                            <table class="admin-table">
                                <thead>
                                <tr>
                                    <th>ID</th>
                                    <th>菜品</th>
                                    <th>档口</th>
                                    <th>份量</th>
                                    <th>热量</th>
                                    <th>蛋白/脂肪/碳水</th>
                                    <th>来源</th>
                                    <th>状态</th>
                                    <th>操作</th>
                                </tr>
                                </thead>
                                <tbody>
                                <c:forEach items="${rows}" var="row">
                                    <tr>
                                        <td>${row.dishId}</td>
                                        <td>
                                            <strong><c:out value="${row.dishName}"/></strong>
                                            <div class="muted">&yen;${row.price}</div>
                                        </td>
                                        <td><c:out value="${row.canteenName}"/> · <c:out value="${row.stallName}"/></td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${row.covered}">${row.servingG} g</c:when>
                                                <c:otherwise>—</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${row.covered}">${row.caloriesKcal} 千卡</c:when>
                                                <c:otherwise><span class="status status-danger">未录入</span></c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${row.covered}">
                                                    ${row.proteinG} / ${row.fatG} / ${row.carbsG} g
                                                </c:when>
                                                <c:otherwise>—</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${row.covered}">
                                                    <c:out value="${row.sourceDesc}"/>
                                                    <div class="muted">可信度 <c:out value="${row.confidenceDesc}"/></div>
                                                </c:when>
                                                <c:otherwise>—</c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td>
                                            <c:choose>
                                                <c:when test="${not row.covered}">
                                                    <span class="status status-pending">缺失</span>
                                                </c:when>
                                                <c:when test="${row.status == 2}">
                                                    <span class="status status-ok">已审核</span>
                                                </c:when>
                                                <c:when test="${row.status == 1}">
                                                    <span class="status status-pending">待复核</span>
                                                </c:when>
                                                <c:otherwise>
                                                    <span class="status">草稿</span>
                                                </c:otherwise>
                                            </c:choose>
                                        </td>
                                        <td class="actions">
                                            <c:url var="editUrl" value="/admin/nutrition">
                                                <c:param name="editDishId" value="${row.dishId}"/>
                                                <c:if test="${not empty status}">
                                                    <c:param name="status" value="${status}"/>
                                                </c:if>
                                            </c:url>
                                            <a class="btn btn-ghost btn-sm" href="${editUrl}">编辑</a>
                                        </td>
                                    </tr>
                                </c:forEach>
                                </tbody>
                            </table>
                        </div>
                    </c:otherwise>
                </c:choose>
            </section>
        </div>
    </main>
</div>

<script src="${ctx}/static/js/admin-drawer.js?v=20261208" defer></script>
</body>
</html>
