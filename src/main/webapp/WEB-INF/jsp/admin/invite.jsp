<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="zh-CN">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>邀请码 · 福工商干饭雷达</title>
    <link rel="stylesheet" href="${ctx}/static/css/app.css">
    <script src="${pageContext.request.contextPath}/static/js/loading.js?v=20261202" defer></script>
    <link rel="stylesheet" href="${ctx}/static/css/admin.css?v=20261208">
</head>
<body class="admin-body">

<div class="admin-shell">
    <jsp:include page="common/sidebar.jsp">
        <jsp:param name="active" value="invite"/>
    </jsp:include>

    <main class="admin-main">
        <div class="admin-topbar">
            <div>
                <h1>管理员邀请码</h1>
                <p class="muted">无状态签名码，不落库；注册页填对即注册为管理员。</p>
            </div>
            <div>
                <span class="muted"><c:out value="${sessionScope.loginUser.nickname}"/></span>
                <a class="btn btn-ghost btn-sm" href="${ctx}/logout">退出</a>
            </div>
        </div>

        <section class="admin-card">
            <div class="admin-card-head">
                <h2>生成邀请码</h2>
                <span class="muted">有效期越短越安全</span>
            </div>

            <c:choose>
                <c:when test="${inviteEnabled}">
                    <div class="form-row">
                        <div class="form-group">
                            <label class="form-label" for="inviteTtl">有效期</label>
                            <select class="form-select" id="inviteTtl">
                                <option value="2">2 小时</option>
                                <option value="12">12 小时</option>
                                <option value="24" selected>24 小时</option>
                                <option value="72">72 小时</option>
                            </select>
                        </div>
                        <div class="form-group">
                            <label class="form-label">&nbsp;</label>
                            <button class="btn btn-primary" id="inviteGenerateBtn" type="button"
                                    data-ctx="${ctx}">生成邀请码</button>
                        </div>
                    </div>

                    <div id="inviteError" class="alert alert-error" role="alert" hidden></div>

                    <div id="inviteResult" hidden>
                        <div class="form-group">
                            <label class="form-label" for="inviteCode">邀请码（仅本次显示）</label>
                            <div style="display:flex;gap:10px;flex-wrap:wrap;">
                                <input class="form-input" id="inviteCode" type="text" readonly
                                       style="flex:1;min-width:260px;font-family:Consolas,Menlo,monospace;letter-spacing:.05em;">
                                <button class="btn btn-ghost" id="inviteCopyBtn" type="button">复制</button>
                            </div>
                            <p class="form-help" id="inviteMeta"></p>
                        </div>
                    </div>

                    <p class="form-help">
                        邀请码只存在于本页面，刷新即消失；服务端只保存签名密钥，不保存码。
                        码泄露时可更换密钥让全部历史码立即失效。
                    </p>
                </c:when>
                <c:otherwise>
                    <div class="alert alert-error">
                        邀请码功能未开启：请配置 admin.invite.secret，或保证用户主目录下
                        .local/share/campus-eat 目录可写。
                    </div>
                </c:otherwise>
            </c:choose>
        </section>

        <c:if test="${inviteEnabled}">
            <section class="admin-card" style="margin-top: 16px;">
                <div class="admin-card-head">
                    <h2>食堂商家邀请码</h2>
                    <span class="muted">码只限定食堂；注册待审核，通过后商家自行上传店铺</span>
                </div>

                <div class="form-row">
                    <div class="form-group">
                        <label class="form-label" for="canteenInviteCanteen">食堂</label>
                        <select class="form-select" id="canteenInviteCanteen">
                            <c:forEach items="${canteens}" var="canteen">
                                <option value="${canteen.id}">
                                    <c:out value="${canteen.name}"/>
                                </option>
                            </c:forEach>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="canteenInviteTtl">有效期</label>
                        <select class="form-select" id="canteenInviteTtl">
                            <option value="2">2 小时</option>
                            <option value="12">12 小时</option>
                            <option value="24" selected>24 小时</option>
                            <option value="72">72 小时</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label">&nbsp;</label>
                        <button class="btn btn-primary" id="canteenInviteGenerateBtn" type="button"
                                data-ctx="${ctx}">生成食堂码</button>
                    </div>
                </div>

                <div id="canteenInviteError" class="alert alert-error" role="alert" hidden></div>

                <div id="canteenInviteResult" hidden>
                    <div class="form-group">
                        <label class="form-label" for="canteenInviteCode">食堂邀请码（仅本次显示）</label>
                        <div style="display:flex;gap:10px;flex-wrap:wrap;">
                            <input class="form-input" id="canteenInviteCode" type="text" readonly
                                   style="flex:1;min-width:260px;font-family:Consolas,Menlo,monospace;letter-spacing:.05em;">
                            <button class="btn btn-ghost" id="canteenInviteCopyBtn" type="button">复制</button>
                        </div>
                        <p class="form-help" id="canteenInviteMeta"></p>
                    </div>
                </div>

                <p class="form-help">
                    码内只绑定食堂，商家不能跨食堂开店；注册后进入“用户管理 → 待审核”，
                    管理员通过后商家登录自行上传店铺，店铺默认停用，需管理员启用后上线。
                </p>
            </section>
        </c:if>
    </main>
</div>

<script src="${ctx}/static/js/admin-invite.js?v=20261202b"></script>
</body>
</html>
