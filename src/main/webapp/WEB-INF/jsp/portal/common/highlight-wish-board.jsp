<%--
    许愿池榜单：漂流瓶页、档口后台、管理员后台共用。
    引入前设置 wishScope（portal / merchant / admin），数据由 highlight-wish.js 加载。
--%>
<c:if test="${highlightEnabled and highlightWishBoardEnabled}">
    <section class="hl-section hl-wish" data-hl-wish data-ctx="${ctx}" data-scope="${wishScope}"
             aria-label="许愿池榜单">
        <div class="section-head hl-head">
            <div>
                <p class="eyebrow">WISH BOARD</p>
                <h2>
                    <c:choose>
                        <c:when test="${wishScope == 'merchant'}">学生许愿</c:when>
                        <c:when test="${wishScope == 'admin'}">许愿总榜</c:when>
                        <c:otherwise>本周许愿榜</c:otherwise>
                    </c:choose>
                </h2>
                <p>
                    <c:choose>
                        <c:when test="${wishScope == 'merchant'}">只统计本档口相关、审核通过的许愿。</c:when>
                        <c:when test="${wishScope == 'admin'}">全站许愿聚合，不展示用户身份。</c:when>
                        <c:otherwise>看看大家最近想在食堂吃到什么，只统计审核通过的愿望。</c:otherwise>
                    </c:choose>
                </p>
            </div>
            <button class="btn btn-ghost btn-sm" type="button" data-hl-wish-toggle hidden>查看完整榜单</button>
        </div>
        <div class="hl-wish-body" data-hl-wish-body aria-live="polite">
            <p class="hl-empty">正在汇总许愿…</p>
        </div>
    </section>
</c:if>
