<%--
    一餐组合榜：榜单页与菜品详情页共用。
    页面在引入前设置 comboDishId（详情页）或留空（榜单页），
    数据由 static/js/highlight-combo.js 异步加载。
--%>
<c:if test="${highlightEnabled and highlightComboEnabled}">
    <section class="hl-section hl-combo" id="comboRank" data-hl-combo data-ctx="${ctx}"
             data-dish-id="${comboDishId}" aria-label="一餐组合榜">
        <div class="section-head hl-head">
            <div>
                <p class="eyebrow">MEAL COMBO</p>
                <h2>${empty comboDishId ? '一餐组合榜' : '最常搭配'}</h2>
                <p>${empty comboDishId
                        ? '按近 90 天真实摇中的组合聚合，同一组合出现两次以上才上榜。'
                        : '这道菜最近常被一起摇中，搭着点更稳。'}</p>
            </div>
            <c:if test="${empty comboDishId}">
                <a class="btn btn-ghost btn-sm" href="${ctx}/pick">去摇一摇</a>
            </c:if>
        </div>
        <div class="hl-combo-list" data-hl-combo-list aria-live="polite">
            <p class="hl-empty">正在翻大家的一餐组合…</p>
        </div>
    </section>
</c:if>
