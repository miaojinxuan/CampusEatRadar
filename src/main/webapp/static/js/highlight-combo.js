/*
 * 一餐组合榜：榜单页与菜品详情页共用。
 * 有 data-dish-id 时请求“最常搭配”，否则请求全站组合榜。
 */
(function () {
    'use strict';

    var root = document.querySelector('[data-hl-combo]');
    if (!root) {
        return;
    }
    var list = root.querySelector('[data-hl-combo-list]');
    var ctx = root.getAttribute('data-ctx') || '';
    var dishId = root.getAttribute('data-dish-id') || '';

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

    function buildCard(combo, index) {
        var card = el('article', 'hl-combo-card');

        var head = el('div', 'hl-combo-head');
        var no = el('span', 'hl-combo-no');
        no.textContent = String(index + 1);
        head.appendChild(no);
        var text = el('strong', 'hl-combo-text');
        text.textContent = combo.comboText || '';
        head.appendChild(text);
        var count = el('span', 'hl-combo-count');
        count.textContent = '被摇中 ' + combo.count + ' 次';
        head.appendChild(count);
        card.appendChild(head);

        var items = el('ul', 'hl-combo-items');
        var comboItems = combo.items || [];
        for (var i = 0; i < comboItems.length; i++) {
            var item = comboItems[i];
            var li = el('li');
            var link = el('a');
            link.href = ctx + '/dish/' + item.dishId;
            link.textContent = item.name || '';
            li.appendChild(link);
            if (item.price !== null && item.price !== undefined) {
                var price = el('span', 'hl-combo-price');
                price.textContent = '¥' + item.price;
                li.appendChild(price);
            }
            items.appendChild(li);
        }
        card.appendChild(items);

        var meta = el('div', 'hl-combo-meta');
        if (combo.totalPrice !== null && combo.totalPrice !== undefined) {
            var total = el('span');
            total.textContent = '组合约 ¥' + combo.totalPrice;
            meta.appendChild(total);
        }
        if (combo.totalKcal) {
            var kcal = el('span');
            kcal.textContent = '约 ' + combo.totalKcal + ' 千卡';
            meta.appendChild(kcal);
        }
        card.appendChild(meta);
        return card;
    }

    function render(combos) {
        if (!combos || !combos.length) {
            showEmpty(dishId
                ? '这道菜的组合样本还不够，先看看别的搭配。'
                : '组合样本还不够，等大家多摇几次就开榜。');
            return;
        }
        list.textContent = '';
        for (var i = 0; i < combos.length; i++) {
            list.appendChild(buildCard(combos[i], i));
        }
    }

    var url = dishId
        ? ctx + '/api/highlight/combos/of-dish/' + encodeURIComponent(dishId) + '?limit=3'
        : ctx + '/api/highlight/combos?limit=10';

    fetch(url, {credentials: 'same-origin'})
        .then(function (res) {
            return res.json();
        })
        .then(function (json) {
            if (json && json.code === 0) {
                render(json.data);
            } else {
                showEmpty('组合榜暂时不可用，晚点再来。');
            }
        })
        .catch(function () {
            showEmpty('组合榜暂时不可用，晚点再来。');
        });
})();
