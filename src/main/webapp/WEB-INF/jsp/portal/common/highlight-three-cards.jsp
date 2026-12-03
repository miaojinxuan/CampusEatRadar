<%--
    三张卡决策器：嵌在摇一摇页，只读推荐，不改原摇一摇流程。
    数据由 static/js/highlight-cards.js 请求 /api/highlight/three-cards。
--%>
<c:if test="${highlightEnabled and highlightThreeCardsEnabled}">
    <section class="hl-section hl-three-cards" data-hl-cards data-ctx="${ctx}" hidden
             aria-label="三张卡决策器">
        <div class="section-head hl-head">
            <div>
                <p class="eyebrow">THREE CARDS</p>
                <h2>今天的三张卡</h2>
                <p>按你的口味、预算和营养目标各挑一道；不满意就换一批。</p>
            </div>
            <button class="btn btn-ghost btn-sm" type="button" data-hl-cards-refresh>换一批</button>
        </div>
        <p class="hl-card-note" data-hl-cards-note hidden></p>
        <div class="hl-card-grid" data-hl-cards-list aria-live="polite"></div>
    </section>
</c:if>
