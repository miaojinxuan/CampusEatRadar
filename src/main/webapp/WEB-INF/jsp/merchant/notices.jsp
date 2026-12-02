<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib prefix="c" uri="http://java.sun.com/jsp/jstl/core" %>
<c:set var="pageTitle" value="通知中心"/>
<c:set var="active" value="notices"/>
<%@ include file="common/header.jsp" %>

<div class="merchant-page-head">
    <div>
        <h1>通知中心</h1>
        <p>审核结果、系统消息都在这里；共 ${total} 条，未读 ${unreadCount} 条。</p>
    </div>
    <form method="post" action="${ctx}/merchant/notices/read-all">
        <button class="btn btn-ghost btn-sm" type="submit"
                <c:if test="${unreadCount == 0}">disabled</c:if>>全部标为已读</button>
    </form>
</div>

<c:if test="${not empty message}">
    <div class="alert alert-success"><c:out value="${message}"/></div>
</c:if>

<div class="notice-tabs" role="tablist">
    <a class="notice-tab ${onlyUnread ? '' : 'active'}"
       href="${ctx}/merchant/notices">全部 <span>${total}</span></a>
    <a class="notice-tab ${onlyUnread ? 'active' : ''}"
       href="${ctx}/merchant/notices?unread=1">未读 <span>${unreadCount}</span></a>
</div>

<div class="merchant-card">
    <c:choose>
        <c:when test="${empty notices}">
            <div class="merchant-empty">
                <c:choose>
                    <c:when test="${onlyUnread}">没有未读通知，全部处理完了。</c:when>
                    <c:otherwise>暂无通知。审核结果和系统消息会出现在这里。</c:otherwise>
                </c:choose>
            </div>
        </c:when>
        <c:otherwise>
            <ul class="notice-list">
                <c:forEach items="${notices}" var="notice">
                    <li class="notice-item ${notice.isRead == 0 ? 'is-unread' : ''}">
                        <span class="notice-dot" aria-hidden="true"></span>
                        <div class="notice-body">
                            <div class="notice-title">
                                <span class="notice-type"><c:out value="${notice.typeDesc}"/></span>
                                <c:out value="${notice.title}"/>
                            </div>
                            <p class="notice-content"><c:out value="${notice.content}"/></p>
                            <div class="notice-meta">${notice.createTime}</div>
                        </div>
                        <c:if test="${notice.isRead == 0}">
                            <form method="post" action="${ctx}/merchant/notices/${notice.id}/read">
                                <input type="hidden" name="pageNum" value="${pageNum}">
                                <input type="hidden" name="unread" value="${onlyUnread ? 1 : 0}">
                                <button class="btn btn-ghost btn-sm" type="submit">标为已读</button>
                            </form>
                        </c:if>
                    </li>
                </c:forEach>
            </ul>

            <c:if test="${totalPages > 1}">
                <c:url var="prevUrl" value="/merchant/notices">
                    <c:param name="pageNum" value="${pageNum - 1}"/>
                    <c:param name="unread" value="${onlyUnread ? 1 : 0}"/>
                </c:url>
                <c:url var="nextUrl" value="/merchant/notices">
                    <c:param name="pageNum" value="${pageNum + 1}"/>
                    <c:param name="unread" value="${onlyUnread ? 1 : 0}"/>
                </c:url>
                <div class="pagination">
                    <c:if test="${pageNum > 1}">
                        <a href="${prevUrl}">上一页</a>
                    </c:if>
                    <span>第 ${pageNum} / ${totalPages} 页</span>
                    <c:if test="${pageNum < totalPages}">
                        <a href="${nextUrl}">下一页</a>
                    </c:if>
                </div>
            </c:if>
        </c:otherwise>
    </c:choose>
</div>

<%@ include file="common/footer.jsp" %>
