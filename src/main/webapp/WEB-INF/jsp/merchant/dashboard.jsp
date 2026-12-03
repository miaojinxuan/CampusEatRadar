<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="pageTitle" value="经营概览"/>
<c:set var="active" value="dashboard"/>
<%@ include file="common/header.jsp" %>

<div class="merchant-page-head">
    <div>
        <h1>你好，<c:out value="${sessionScope.loginUser.nickname}"/></h1>
        <p>这里只保留经营相关信息：店铺状态、菜品和待办。</p>
    </div>
    <div class="merchant-actions">
        <a class="btn btn-primary btn-sm" href="${ctx}/merchant/dishes">新增菜品</a>
        <a class="btn btn-ghost btn-sm" href="${ctx}/merchant/stall">修改店铺</a>
    </div>
</div>

<div class="merchant-grid">
    <section class="merchant-card merchant-col-8">
        <h2 class="merchant-card-title">店铺状态</h2>
        <c:choose>
            <c:when test="${!hasStall}">
                <span class="merchant-status is-pending">待上传店铺</span>
                <p style="margin:12px 0 0;color:var(--muted);font-size:13px;">
                    邀请码已限定食堂，上传店铺后由管理员审核启用。
                </p>
            </c:when>
            <c:otherwise>
                <div style="display:flex;align-items:center;gap:10px;flex-wrap:wrap;">
                    <strong style="font-size:18px;"><c:out value="${stall.name}"/></strong>
                    <c:choose>
                        <c:when test="${stall.status == 1}">
                            <span class="merchant-status is-online">营业中</span>
                        </c:when>
                        <c:when test="${stall.status == 0}">
                            <span class="merchant-status is-disabled">待启用</span>
                        </c:when>
                        <c:otherwise>
                            <span class="merchant-status is-disabled">已停用</span>
                        </c:otherwise>
                    </c:choose>
                </div>
                <p style="margin:10px 0 0;color:var(--muted);font-size:13px;">
                    <c:out value="${canteen.name}"/> · ${stall.floorNo}F · <c:out value="${stall.category}"/>
                </p>
                <c:if test="${stall.status != 1}">
                    <p style="margin:8px 0 0;color:#a35a00;font-size:13px;background:#fff4e5;padding:8px 10px;border-radius:8px;">
                        当前店铺尚未上线，管理员启用后顾客才能看到。
                    </p>
                </c:if>
            </c:otherwise>
        </c:choose>

        <h3 style="margin:20px 0 10px;font-size:14px;">上线清单</h3>
        <ul class="merchant-checklist">
            <li class="${hasStall ? 'done' : ''}">
                <span class="dot">${hasStall ? '✓' : '1'}</span>完善店铺资料
            </li>
            <li class="${dishTotal > 0 ? 'done' : ''}">
                <span class="dot">${dishTotal > 0 ? '✓' : '2'}</span>上传至少 1 个菜品
            </li>
            <li class="${stall.status == 1 ? 'done' : ''}">
                <span class="dot">${stall.status == 1 ? '✓' : '3'}</span>等待管理员启用店铺
            </li>
        </ul>
    </section>

    <section class="merchant-card merchant-col-4">
        <h2 class="merchant-card-title">经营数据</h2>
        <div style="display:flex;gap:24px;flex-wrap:wrap;">
            <div class="merchant-stat">
                <span class="num">${dishTotal}</span>
                <span class="label">菜品总数</span>
            </div>
            <div class="merchant-stat">
                <span class="num">${dishOn}</span>
                <span class="label">在售菜品</span>
            </div>
            <div class="merchant-stat">
                <span class="num">${unread}</span>
                <span class="label">未读通知</span>
            </div>
        </div>
        <div class="merchant-actions" style="margin-top:18px;">
            <a class="btn btn-primary btn-sm" href="${ctx}/merchant/dishes">管理菜品</a>
            <a class="btn btn-ghost btn-sm" href="${ctx}/merchant/stall">店铺资料</a>
        </div>
    </section>

    <c:set var="wishScope" value="merchant"/>
    <%@ include file="../portal/common/highlight-wish-board.jsp" %>

    <section class="merchant-card merchant-col-12" id="notices">
        <div style="display:flex;align-items:center;justify-content:space-between;gap:10px;">
            <h2 class="merchant-card-title" style="margin:0;">最新通知</h2>
            <a class="btn btn-ghost btn-sm" href="${ctx}/merchant/notices">查看全部</a>
        </div>
        <c:choose>
            <c:when test="${empty notices}">
                <div class="merchant-empty">暂无通知。审核结果和系统消息会出现在这里。</div>
            </c:when>
            <c:otherwise>
                <ul class="merchant-notice-list">
                    <c:forEach items="${notices}" var="notice">
                        <li>
                            <strong><c:out value="${notice.title}"/></strong>
                            <span style="color:var(--muted);margin-left:6px;"><c:out value="${notice.content}"/></span>
                            <span class="time">${notice.createTime}</span>
                        </li>
                    </c:forEach>
                </ul>
            </c:otherwise>
        </c:choose>
    </section>
</div>

<script src="${ctx}/static/js/highlight-wish.js?v=20261210" defer></script>
<%@ include file="common/footer.jsp" %>
