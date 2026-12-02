<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<%@ taglib prefix="fn" uri="http://java.sun.com/jsp/jstl/functions" %>
<c:set var="pageTitle" value="${hasStall ? '修改店铺' : '上传店铺'}"/>
<c:set var="active" value="stall"/>
<%@ include file="common/header.jsp" %>

<div class="merchant-page-head">
    <div>
        <h1>${hasStall ? '修改店铺资料' : '上传我的店铺'}</h1>
        <p>邀请码只限定食堂，具体店铺在这里填写；保存后需管理员启用才会在平台上线。</p>
    </div>
</div>

<c:if test="${not empty message}">
    <div class="alert alert-success"><c:out value="${message}"/></div>
</c:if>
<c:if test="${not empty error}">
    <div class="alert alert-error" role="alert"><c:out value="${error}"/></div>
</c:if>

<c:choose>
    <c:when test="${empty canteen}">
        <div class="merchant-card">
            <div class="alert alert-error" role="alert">
                当前账号未绑定食堂，请联系管理员重新发放食堂邀请码。
            </div>
        </div>
    </c:when>
    <c:otherwise>
        <div class="merchant-grid">
            <section class="merchant-card merchant-col-8">
                <h2 class="merchant-card-title">所属食堂</h2>
                <p style="margin:0;color:var(--ink);">
                    <strong><c:out value="${canteen.name}"/></strong>
                    <c:if test="${not empty canteen.area}"> · <c:out value="${canteen.area}"/></c:if>
                    <span style="color:var(--muted);margin-left:6px;">（由邀请码锁定，不能修改）</span>
                </p>

                <c:if test="${hasStall}">
                    <div style="margin-top:16px;">
                        <span style="color:var(--muted);font-size:13px;">当前状态：</span>
                        <c:choose>
                            <c:when test="${stall.status == 1}">
                                <span class="merchant-status is-online">营业中</span>
                                <span style="color:var(--muted);font-size:12px;margin-left:6px;">修改后仍保持上线</span>
                            </c:when>
                            <c:otherwise>
                                <span class="merchant-status is-disabled">待管理员启用</span>
                                <span style="color:var(--muted);font-size:12px;margin-left:6px;">启用前不会出现在前台</span>
                            </c:otherwise>
                        </c:choose>
                    </div>
                </c:if>

                <form method="post" action="${ctx}/merchant/stall/save" style="margin-top:18px;">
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
                        <button class="btn btn-primary" type="submit" data-loading-text="保存中…">
                            ${hasStall ? '保存修改' : '提交店铺'}
                        </button>
                    </div>
                </form>
            </section>

            <section class="merchant-card merchant-col-4">
                <h2 class="merchant-card-title">填写说明</h2>
                <ul style="margin:0;padding-left:18px;color:var(--muted);font-size:13px;line-height:2;">
                    <li>食堂已由邀请码锁定，不能跨食堂开店。</li>
                    <li>新店铺保存后默认待启用。</li>
                    <li>管理员启用后，顾客才能在前台看到店铺和菜品。</li>
                    <li>店铺名称在同一食堂同一楼层不能重复。</li>
                </ul>
            </section>
        </div>
    </c:otherwise>
</c:choose>

<%@ include file="common/footer.jsp" %>
