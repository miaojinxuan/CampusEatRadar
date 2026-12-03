<%--
    干饭 Wrapped：个人中心的入口卡 + 同页全屏弹层。
    只读本人区间数据，数据由 static/js/highlight-wrapped.js 加载。
--%>
<c:if test="${highlightEnabled and highlightWrappedEnabled}">
    <section class="taste-card hl-wrapped" data-hl-wrapped data-ctx="${ctx}"
             aria-label="干饭 Wrapped">
        <div class="section-head">
            <div>
                <p class="eyebrow">MEAL WRAPPED</p>
                <h2>我的干饭报告</h2>
                <p>把最近 30 天的记餐、评价和食签，讲成几张卡片。</p>
            </div>
            <button class="btn btn-primary btn-sm" type="button" data-hl-wrapped-open>打开报告</button>
        </div>
        <p class="hl-wrapped-teaser" data-hl-wrapped-teaser>点开看看这段时间的干饭轨迹。</p>

        <div class="hl-cal-mask" data-hl-wrapped-mask hidden></div>
        <div class="hl-wrapped-modal" data-hl-wrapped-modal hidden
             role="dialog" aria-modal="true" aria-labelledby="hlWrappedTitle">
            <div class="hl-wrapped-panel">
                <div class="hl-wrapped-head">
                    <strong id="hlWrappedTitle">我的干饭报告</strong>
                    <button class="hl-cal-close" type="button" data-hl-wrapped-close
                            aria-label="关闭">×</button>
                </div>
                <div class="hl-wrapped-cards" data-hl-wrapped-cards></div>
                <p class="hl-empty" data-hl-wrapped-empty hidden></p>
                <div class="hl-wrapped-pager">
                    <button class="btn btn-ghost btn-sm" type="button" data-hl-wrapped-prev>上一张</button>
                    <span class="hl-wrapped-page" data-hl-wrapped-page>1 / 1</span>
                    <button class="btn btn-ghost btn-sm" type="button" data-hl-wrapped-next>下一张</button>
                </div>
            </div>
        </div>
    </section>
</c:if>
