/*
 * 校园食潮：首页“此刻食堂”前三名卡片组。
 * 只读接口 /api/highlight/food-pulse，固定展示前三名，不做横向滑动；无数据展示空态。
 */
(function () {
    'use strict';

    var root = document.querySelector('[data-hl-pulse]');
    if (!root) {
        return;
    }
    var list = root.querySelector('[data-hl-pulse-list]');
    var ctx = root.getAttribute('data-ctx') || '';
    // 首页只展示前三名，不提供横向滑动，避免露出第四张卡片和滚动条。
    var HOME_LIMIT = 3;

    function el(tag, className) {
        var node = document.createElement(tag);
        if (className) {
            node.className = className;
        }
        return node;
    }

    function showEmpty(text) {
        list.textContent = '';
        var p = el('p', 'hl-empty');
        p.textContent = text;
        list.appendChild(p);
    }

    function buildCard(item, index) {
        var card = el('a', 'hl-pulse-card');
        card.href = ctx + '/dish/' + item.dishId;

        var rank = el('span', 'hl-pulse-rank');
        rank.textContent = String(index + 1);
        card.appendChild(rank);

        var thumb = el('span', 'hl-pulse-thumb');
        if (item.imageUrl) {
            var img = el('img');
            img.src = ctx + item.imageUrl;
            img.alt = item.name || '';
            img.loading = 'lazy';
            thumb.appendChild(img);
        } else {
            var ch = el('span', 'hl-pulse-char');
            ch.textContent = (item.name || '?').substring(0, 1);
            thumb.appendChild(ch);
        }
        card.appendChild(thumb);

        var body = el('span', 'hl-pulse-body');
        var name = el('strong', 'hl-pulse-name');
        name.textContent = item.name || '';
        body.appendChild(name);

        var loc = el('span', 'hl-pulse-loc');
        loc.textContent = item.stallName || '食堂档口';
        body.appendChild(loc);

        var heat = el('span', 'hl-heat');
        var bar = el('span', 'hl-heat-bar');
        // CSP 允许内联样式；这里只控制宽度，不注入任何用户文本。
        bar.style.width = Math.min(Math.max(item.score || 0, 0), 100) + '%';
        heat.appendChild(bar);
        body.appendChild(heat);
        card.appendChild(body);

        var score = el('span', 'hl-pulse-score');
        score.textContent = String(item.score || 0);
        card.appendChild(score);

        if (item.price !== null && item.price !== undefined) {
            var price = el('span', 'hl-pulse-price');
            price.textContent = '¥' + item.price;
            card.appendChild(price);
        }
        return card;
    }

    function render(items) {
        if (!items || !items.length) {
            showEmpty('这个时段还没人摇，来做第一个。');
            return;
        }
        var top = items.slice(0, HOME_LIMIT);
        list.textContent = '';
        for (var i = 0; i < top.length; i++) {
            list.appendChild(buildCard(top[i], i));
        }
    }

    fetch(ctx + '/api/highlight/food-pulse', {credentials: 'same-origin'})
        .then(function (res) {
            return res.json();
        })
        .then(function (json) {
            if (json && json.code === 0) {
                render(json.data);
            } else {
                showEmpty('食潮暂时走神了，晚点再看。');
            }
        })
        .catch(function () {
            showEmpty('食潮暂时走神了，晚点再看。');
        });
})();
