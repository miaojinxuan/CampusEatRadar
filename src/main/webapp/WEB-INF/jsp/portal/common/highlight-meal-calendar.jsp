<%--
    干饭日历：个人中心资料卡下方的月历卡。
    只读本人数据，数据由 static/js/highlight-calendar.js 异步加载；
    点击某天在桌面端打开右侧抽屉、移动端打开底部 Sheet。
--%>
<c:if test="${highlightEnabled and highlightMealCalendarEnabled}">
    <section class="taste-card hl-calendar" data-hl-calendar data-ctx="${ctx}"
             aria-label="干饭日历">
        <div class="section-head">
            <div>
                <p class="eyebrow">MEAL CALENDAR</p>
                <h2>干饭日历</h2>
                <p data-hl-cal-summary>正在统计本月记录…</p>
            </div>
            <span class="chip">只统计你自己的记录</span>
        </div>

        <div class="hl-cal-week" aria-hidden="true">
            <span>一</span><span>二</span><span>三</span><span>四</span>
            <span>五</span><span>六</span><span>日</span>
        </div>
        <div class="hl-cal-grid" data-hl-cal-grid></div>

        <div class="hl-cal-mask" data-hl-cal-mask hidden></div>
        <aside class="hl-cal-drawer" data-hl-cal-drawer hidden
               role="dialog" aria-modal="true" aria-labelledby="hlCalDrawerTitle">
            <div class="hl-cal-drawer-head">
                <strong id="hlCalDrawerTitle" data-hl-cal-title>当天记录</strong>
                <button class="hl-cal-close" type="button" data-hl-cal-close aria-label="关闭">×</button>
            </div>
            <div class="hl-cal-drawer-body" data-hl-cal-body></div>
        </aside>
    </section>
</c:if>
