<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>身体档案 · 福工商干饭雷达</title>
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
            <a class="active" href="${ctx}/nutrition/today">营养</a>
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

            <a class="btn btn-ghost btn-sm" href="${ctx}/user/center">${fn:escapeXml(sessionScope.loginUser.nickname)}</a>
            <a class="btn btn-primary btn-sm" href="${ctx}/logout">退出</a>
        </div>
    </div>
</header>

<main class="container nutrition-page">
    <div class="list-head">
        <div>
            <p class="eyebrow">BODY PROFILE</p>
            <h1>身体档案</h1>
            <p class="muted">只用于计算每日目标，只有你自己能看到；估算值，非医学建议。</p>
        </div>
        <nav class="nutrition-tabs" aria-label="营养页面">
            <a href="${ctx}/nutrition/today">今日</a>
            <a href="${ctx}/nutrition/week">本周</a>
            <a class="active" href="${ctx}/nutrition/profile">身体档案</a>
        </nav>
    </div>

    <c:if test="${not empty message}">
        <div class="alert alert-success"><c:out value="${message}"/></div>
    </c:if>
    <c:if test="${not empty error}">
        <div class="alert alert-error"><c:out value="${error}"/></div>
    </c:if>

    <div class="nutrition-profile-grid">
        <section class="nutrition-section profile-form-card">
            <div class="section-head">
                <h2>填写身体数据</h2>
                <p>目标热量不会低于基础代谢；减脂 / 增肌只做温和调整。</p>
            </div>

            <form method="post" action="${ctx}/nutrition/profile">
                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label" for="gender">性别</label>
                        <select class="form-select" id="gender" name="gender" required>
                            <option value="1" <c:if test="${profile.gender == 1}">selected</c:if>>男</option>
                            <option value="2" <c:if test="${profile.gender == 2}">selected</c:if>>女</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="birthYear">出生年份</label>
                        <input class="form-input" id="birthYear" name="birthYear" type="number"
                               min="1930" max="2016" required value="${profile.birthYear}"
                               placeholder="如 2004">
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label" for="heightCm">身高（cm）</label>
                        <input class="form-input" id="heightCm" name="heightCm" type="number"
                               min="120" max="230" required value="${profile.heightCm}" placeholder="如 172">
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="weightKg">体重（kg）</label>
                        <input class="form-input" id="weightKg" name="weightKg" type="number"
                               step="0.1" min="30" max="250" required value="${profile.weightKg}"
                               placeholder="如 65.5">
                    </div>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label" for="activityLevel">活动量</label>
                        <select class="form-select" id="activityLevel" name="activityLevel" required>
                            <option value="1" <c:if test="${profile.activityLevel == 1}">selected</c:if>>久坐（几乎不运动）</option>
                            <option value="2" <c:if test="${empty profile.activityLevel or profile.activityLevel == 2}">selected</c:if>>轻度（每周 1~3 次）</option>
                            <option value="3" <c:if test="${profile.activityLevel == 3}">selected</c:if>>中度（每周 3~5 次）</option>
                            <option value="4" <c:if test="${profile.activityLevel == 4}">selected</c:if>>高强度（每周 6~7 次）</option>
                            <option value="5" <c:if test="${profile.activityLevel == 5}">selected</c:if>>极高（体力工作/训练）</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="goal">目标</label>
                        <select class="form-select" id="goal" name="goal" required>
                            <option value="1" <c:if test="${profile.goal == 1}">selected</c:if>>减脂（TDEE − 400，不低于 BMR）</option>
                            <option value="2" <c:if test="${empty profile.goal or profile.goal == 2}">selected</c:if>>维持（TDEE）</option>
                            <option value="3" <c:if test="${profile.goal == 3}">selected</c:if>>增肌（TDEE + 300）</option>
                        </select>
                    </div>
                </div>

                <div class="form-actions form-actions-row">
                    <button class="btn btn-primary" type="submit">保存档案</button>
                    <a class="btn btn-ghost" href="${ctx}/nutrition/today">回今日摄入</a>
                </div>
            </form>
        </section>

        <section class="nutrition-section profile-result-card">
            <div class="section-head">
                <h2>计算结果</h2>
                <p>改动身体数据后保存，这里会立即更新。</p>
            </div>
            <c:choose>
                <c:when test="${profile.exists}">
                    <div class="profile-kpis">
                        <div>
                            <span>基础代谢 BMR</span>
                            <strong>${profile.bmr}</strong>
                            <small>千卡/天</small>
                        </div>
                        <div>
                            <span>每日消耗 TDEE</span>
                            <strong>${profile.tdee}</strong>
                            <small>千卡/天</small>
                        </div>
                        <div>
                            <span>目标热量</span>
                            <strong>${profile.targetCalories}</strong>
                            <small>${profile.targetCaloriesMin} ~ ${profile.targetCaloriesMax}</small>
                        </div>
                    </div>
                    <ul class="profile-macros">
                        <li><span>蛋白质</span><strong>${profile.targetProtein} g</strong></li>
                        <li><span>脂肪</span><strong>${profile.targetFat} g</strong></li>
                        <li><span>碳水</span><strong>${profile.targetCarbs} g</strong></li>
                    </ul>
                    <p class="muted">
                        年龄 ${profile.age} 岁 · ${profile.genderDesc} · ${profile.activityDesc} · 目标 ${profile.goalDesc}
                    </p>
                    <p class="muted">估算值，非医学建议；有基础疾病请咨询医生或营养师。</p>
                </c:when>
                <c:otherwise>
                    <div class="empty-state">
                        <p>还没有保存过档案。</p>
                        <p class="muted">填完左侧数据后点「保存档案」，今日页就会显示目标与剩余可吃。</p>
                    </div>
                </c:otherwise>
            </c:choose>
        </section>
    </div>
</main>

<footer class="site-footer">
    <div class="container">
        <span>福工商干饭雷达 · 饮食营养</span>
        <span>身体数据仅本人可见</span>
    </div>
</footer>

</body>
</html>
