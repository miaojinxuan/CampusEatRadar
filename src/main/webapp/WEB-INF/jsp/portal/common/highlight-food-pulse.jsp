<%--
    校园食潮：首页“此刻食堂”前三名卡片组。
    片段由 portal/index.jsp 引入，数据由 static/js/highlight-pulse.js 异步加载。
--%>
<c:if test="${highlightEnabled and highlightFoodPulseEnabled}">
    <section class="hl-section" id="foodPulse" data-hl-pulse data-ctx="${ctx}"
             aria-label="校园食潮">
        <div class="section-head hl-head">
            <div>
                <p class="eyebrow">CAMPUS FOOD PULSE</p>
                <h2>此刻食堂</h2>
                <p>近 24 小时同学们摇过、吃过、评过的菜，每 60 秒刷新。</p>
            </div>
            <a class="btn btn-ghost btn-sm" href="${ctx}/ranks">更多榜单</a>
        </div>
        <div class="hl-pulse-track" data-hl-pulse-list aria-live="polite">
            <p class="hl-empty">正在看看大家在吃什么…</p>
        </div>
    </section>
</c:if>
