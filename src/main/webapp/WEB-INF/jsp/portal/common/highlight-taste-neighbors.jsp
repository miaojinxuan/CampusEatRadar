<%--
    口味邻居：仅在自己的画像页展示，只读公开画像数据。
    数据由 static/js/highlight-neighbors.js 请求 /api/highlight/taste-neighbors。
--%>
<c:if test="${highlightEnabled and highlightTasteNeighborsEnabled and taste.self}">
    <section class="taste-section hl-neighbors" data-hl-neighbors data-ctx="${ctx}"
             aria-label="口味邻居">
        <div class="section-head">
            <div>
                <p class="eyebrow">TASTE NEIGHBORS</p>
                <h2>口味邻居</h2>
                <p>和你口味最像的同学，只统计公开画像，不展示隐私字段。</p>
            </div>
        </div>
        <div class="hl-neighbor-grid" data-hl-neighbor-list aria-live="polite">
            <p class="hl-empty">正在匹配…</p>
        </div>
    </section>
</c:if>
