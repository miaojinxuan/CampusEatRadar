/*
 * 三张卡决策器：在摇一摇页读取当前筛选条件，请求只读推荐并渲染三张卡。
 * 推荐不写库；“就它了”调用现有记一餐接口 /api/nutrition/log。
 */
(function () {
    'use strict';

    var root = document.querySelector('[data-hl-cards]');
    var trigger = document.getElementById('threeCardsBtn');
    if (!root || !trigger) {
        return;
    }
    var list = root.querySelector('[data-hl-cards-list]');
    var note = root.querySelector('[data-hl-cards-note]');
    var refresh = root.querySelector('[data-hl-cards-refresh]');
    var ctx = root.getAttribute('data-ctx') || '';

    function el(tag, className) {
        var node = document.createElement(tag);
        if (className) {
            node.className = className;
        }
        return node;
    }

    function setNote(text) {
        if (!note) {
            return;
        }
        if (text) {
            note.textContent = text;
            note.hidden = false;
        } else {
            note.textContent = '';
            note.hidden = true;
        }
    }

    function readForm() {
        var params = new URLSearchParams();
        var mealType = document.getElementById('mealType');
        var canteenId = document.getElementById('canteenId');
        var maxPrice = document.getElementById('maxPrice');
        var noSpicy = document.getElementById('noSpicy');

        if (mealType && mealType.value) {
            params.append('mealType', mealType.value);
        }
        if (canteenId && canteenId.value) {
            params.append('canteenId', canteenId.value);
        }
        if (maxPrice && maxPrice.value) {
            params.append('maxPrice', maxPrice.value);
        }
        if (noSpicy && noSpicy.checked) {
            params.append('noSpicy', 'true');
        }
        return params;
    }

    function buildCard(card) {
        var article = el('article', 'hl-card');

        var top = el('div', 'hl-card-top');
        var badge = el('span', 'hl-card-type type-' + card.type);
        badge.textContent = card.typeName || '';
        top.appendChild(badge);
        if (card.bayesScore !== null && card.bayesScore !== undefined) {
            var bayes = el('span', 'hl-card-bayes');
            bayes.textContent = '口碑 ' + card.bayesScore;
            top.appendChild(bayes);
        }
        article.appendChild(top);

        var main = el('div', 'hl-card-main');
        var thumb = el('span', 'hl-card-thumb');
        if (card.imageUrl) {
            var img = el('img');
            img.src = ctx + card.imageUrl;
            img.alt = card.name || '';
            img.loading = 'lazy';
            thumb.appendChild(img);
        } else {
            var ch = el('span', 'hl-card-char');
            ch.textContent = (card.name || '?').substring(0, 1);
            thumb.appendChild(ch);
        }
        main.appendChild(thumb);

        var info = el('div', 'hl-card-info');
        var name = el('h3', 'hl-card-name');
        name.textContent = card.name || '';
        info.appendChild(name);
        var loc = el('p', 'hl-card-loc');
        var locParts = [];
        if (card.canteenName) {
            locParts.push(card.canteenName);
        }
        if (card.stallName) {
            locParts.push(card.stallName);
        }
        if (card.floorNo !== null && card.floorNo !== undefined) {
            locParts.push(card.floorNo + ' 楼');
        }
        loc.textContent = locParts.join(' · ') || '食堂档口';
        info.appendChild(loc);
        main.appendChild(info);
        article.appendChild(main);

        var metrics = el('div', 'hl-card-metrics');
        if (card.price !== null && card.price !== undefined) {
            var price = el('span');
            price.textContent = '¥' + card.price;
            metrics.appendChild(price);
        }
        if (card.kcal) {
            var kcal = el('span');
            kcal.textContent = '约 ' + card.kcal + ' 千卡';
            metrics.appendChild(kcal);
        }
        if (card.protein) {
            var protein = el('span');
            protein.textContent = '蛋白质 ' + card.protein + 'g';
            metrics.appendChild(protein);
        }
        article.appendChild(metrics);

        var reason = el('p', 'hl-card-reason');
        reason.textContent = card.reason || '';
        article.appendChild(reason);

        var actions = el('div', 'hl-card-actions');
        var pickBtn = el('button', 'btn btn-primary btn-sm');
        pickBtn.type = 'button';
        pickBtn.textContent = '就它了';
        pickBtn.addEventListener('click', function () {
            logMeal(card, pickBtn);
        });
        actions.appendChild(pickBtn);

        var detail = el('a', 'btn btn-ghost btn-sm');
        detail.href = ctx + '/dish/' + card.dishId;
        detail.textContent = '看详情';
        actions.appendChild(detail);
        article.appendChild(actions);
        return article;
    }

    function render(cards) {
        list.textContent = '';
        if (!cards || cards.length < 3) {
            setNote('候选不足 3 道，先用上面的摇一摇吧。');
            return;
        }
        setNote('');
        for (var i = 0; i < cards.length; i++) {
            list.appendChild(buildCard(cards[i]));
        }
    }

    function logMeal(card, button) {
        var mealType = document.getElementById('mealType');
        var clientId = 'hlcards-' + Date.now().toString(36) + '-'
            + Math.random().toString(36).slice(2, 10);
        button.disabled = true;
        button.textContent = '记录中…';
        fetch(ctx + '/api/nutrition/log', {
            method: 'POST',
            credentials: 'same-origin',
            headers: {'Content-Type': 'application/json'},
            body: JSON.stringify({
                dishId: card.dishId,
                mealType: mealType && mealType.value ? Number(mealType.value) : 2,
                servings: 1,
                clientId: clientId
            })
        }).then(function (res) {
            return res.json();
        }).then(function (json) {
            if (json && json.code === 0) {
                button.textContent = '已记一餐';
                setNote('已把「' + card.name + '」记进今天的一餐。');
            } else {
                button.disabled = false;
                button.textContent = '就它了';
                setNote((json && json.message) ? json.message : '这道菜暂时记不了，先去详情页看看。');
            }
        }).catch(function () {
            button.disabled = false;
            button.textContent = '就它了';
            setNote('网络开小差了，稍后再试。');
        });
    }

    function load() {
        root.hidden = false;
        list.textContent = '';
        setNote('正在按你的口味挑菜…');
        fetch(ctx + '/api/highlight/three-cards', {
            method: 'POST',
            credentials: 'same-origin',
            headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
            body: readForm().toString()
        }).then(function (res) {
            return res.json();
        }).then(function (json) {
            if (json && json.code === 0) {
                render(json.data);
            } else {
                setNote('三张卡暂时生成不了，先用摇一摇吧。');
            }
        }).catch(function () {
            setNote('三张卡暂时生成不了，先用摇一摇吧。');
        });
    }

    trigger.addEventListener('click', load);
    if (refresh) {
        refresh.addEventListener('click', load);
    }
})();
