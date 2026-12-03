/*
 * 干饭 Wrapped：个人中心入口卡 + 同页全屏弹层。
 * 只读 /api/highlight/wrapped（仅本人），前端用 DOM 渲染叙事卡片。
 */
(function () {
    'use strict';

    var root = document.querySelector('[data-hl-wrapped]');
    if (!root) {
        return;
    }
    var openBtn = root.querySelector('[data-hl-wrapped-open]');
    var modal = root.querySelector('[data-hl-wrapped-modal]');
    var mask = root.querySelector('[data-hl-wrapped-mask]');
    var closeBtn = root.querySelector('[data-hl-wrapped-close]');
    var cardsBox = root.querySelector('[data-hl-wrapped-cards]');
    var emptyEl = root.querySelector('[data-hl-wrapped-empty]');
    var pageEl = root.querySelector('[data-hl-wrapped-page]');
    var prevBtn = root.querySelector('[data-hl-wrapped-prev]');
    var nextBtn = root.querySelector('[data-hl-wrapped-next]');
    var teaser = root.querySelector('[data-hl-wrapped-teaser]');
    var ctx = root.getAttribute('data-ctx') || '';

    var cards = [];
    var index = 0;
    var loaded = false;
    var loading = false;
    var trigger = null;

    function el(tag, className) {
        var node = document.createElement(tag);
        if (className) {
            node.className = className;
        }
        return node;
    }

    function money(value) {
        var number = Number(value || 0);
        return number.toFixed(2);
    }

    function line(text, className) {
        var p = el('p', className || 'hl-wrapped-line');
        p.textContent = text;
        return p;
    }

    function big(value, unit) {
        var wrap = el('div', 'hl-wrapped-big-wrap');
        var strong = el('strong', 'hl-wrapped-big');
        strong.textContent = value;
        wrap.appendChild(strong);
        if (unit) {
            var span = el('span', 'hl-wrapped-unit');
            span.textContent = unit;
            wrap.appendChild(span);
        }
        return wrap;
    }

    function rankList(items, nameKey) {
        var wrap = el('div', 'hl-wrapped-list');
        if (!items || !items.length) {
            wrap.appendChild(line('还没有足够的记录。', 'hl-wrapped-muted'));
            return wrap;
        }
        for (var i = 0; i < items.length; i++) {
            var row = el('div', 'hl-wrapped-row');
            var name = el('span');
            name.textContent = items[i][nameKey] || '';
            var count = el('strong');
            count.textContent = items[i].count + ' 次';
            row.appendChild(name);
            row.appendChild(count);
            wrap.appendChild(row);
        }
        return wrap;
    }

    function bar(label, actual, target, rate) {
        var wrap = el('div', 'hl-wrapped-bar-wrap');
        var head = el('div', 'hl-wrapped-bar-head');
        var left = el('span');
        left.textContent = label;
        var right = el('strong');
        right.textContent = actual + (target ? ' / ' + target : '') + ' · ' + rate + '%';
        head.appendChild(left);
        head.appendChild(right);
        wrap.appendChild(head);
        var track = el('div', 'hl-wrapped-bar');
        var fill = el('span');
        // CSP 允许内联样式；仅控制进度条宽度。
        fill.style.width = Math.min(Math.max(rate || 0, 0), 100) + '%';
        track.appendChild(fill);
        wrap.appendChild(track);
        return wrap;
    }

    function pushCard(kicker, title, nodes) {
        cards.push({kicker: kicker, title: title, nodes: nodes});
    }

    function build(data) {
        cards = [];
        pushCard('01 / 总量', '这段时间，你认真吃了饭', [
            big(data.mealCount, '餐'),
            line('吃了 ' + data.dishKinds + ' 种菜'),
            line('摇中后确认吃过 ' + data.eatenCount + ' 次')
        ]);

        var dishNodes = [rankList(data.topDishes, 'name')];
        pushCard('02 / 最常吃', '这几道菜出现了不止一次', dishNodes);

        var canteenNodes = [rankList(data.topCanteens, 'canteenName')];
        pushCard('03 / 常去食堂', '你的干饭主战场', canteenNodes);

        pushCard('04 / 节奏', '干饭也有自己的节奏', [
            big(data.longestStreak, '天最长连续'),
            line('当前连续 ' + data.currentStreak + ' 天'),
            line('最晚一餐 ' + (data.latestMeal || '暂无记录')),
            line('夜宵 ' + data.lateNightCount + ' 次')
        ]);

        var nutritionNodes = [
            bar('日均热量', data.avgCalories, data.calorieTarget, data.calorieRate),
            bar('日均蛋白质', data.avgProtein, data.proteinTarget, data.proteinRate)
        ];
        if (!data.calorieTarget && !data.proteinTarget) {
            nutritionNodes.push(line('还没有设置营养目标，去画像页补一个吧。', 'hl-wrapped-muted'));
        }
        pushCard('05 / 营养', '热量与蛋白质，够不够？', nutritionNodes);

        pushCard('06 / 评价与花费', '你留下的评价和账单', [
            big(data.reviewCount, '条评价'),
            line('平均 ' + Number(data.reviewAvg || 0).toFixed(1) + ' 分'),
            line('估算花费 ¥' + money(data.estimatedCost)),
            line('收藏 ' + data.favoriteCount + ' 道菜')
        ]);

        pushCard('07 / 人格', '你的干饭人格', [
            big(data.personaName || '干饭新星'),
            line('来自口味画像与近期记录'),
            line('再吃几次，会越来越像你。', 'hl-wrapped-muted')
        ]);

        if (teaser) {
            teaser.textContent = '最近 ' + data.mealCount + ' 餐 · '
                + data.dishKinds + ' 种菜 · ' + (data.personaName || '干饭新星');
        }
        if (emptyEl) {
            emptyEl.textContent = '样本较少，再记几次餐报告会更准。';
            emptyEl.hidden = !data.lowSample;
        }
        index = 0;
        render();
    }

    function render() {
        cardsBox.textContent = '';
        if (!cards.length) {
            pageEl.textContent = '0 / 0';
            prevBtn.disabled = true;
            nextBtn.disabled = true;
            return;
        }
        var card = cards[index];
        var article = el('article', 'hl-wrapped-card');
        var kicker = el('p', 'hl-wrapped-kicker');
        kicker.textContent = card.kicker;
        var title = el('h3', 'hl-wrapped-title');
        title.textContent = card.title;
        article.appendChild(kicker);
        article.appendChild(title);
        for (var i = 0; i < card.nodes.length; i++) {
            article.appendChild(card.nodes[i]);
        }
        cardsBox.appendChild(article);
        pageEl.textContent = (index + 1) + ' / ' + cards.length;
        prevBtn.disabled = index === 0;
        nextBtn.disabled = index === cards.length - 1;
    }

    function load() {
        if (loaded || loading) {
            return;
        }
        loading = true;
        cardsBox.textContent = '';
        if (emptyEl) {
            emptyEl.hidden = true;
        }
        pageEl.textContent = '加载中…';
        fetch(ctx + '/api/highlight/wrapped', {credentials: 'same-origin'})
            .then(function (res) {
                return res.json();
            })
            .then(function (json) {
                loading = false;
                if (json && json.code === 0 && json.data) {
                    loaded = true;
                    build(json.data);
                } else {
                    fail();
                }
            })
            .catch(function () {
                loading = false;
                fail();
            });
    }

    function fail() {
        cards = [];
        cardsBox.textContent = '';
        if (emptyEl) {
            emptyEl.textContent = '报告暂时生成不了，稍后再试。';
            emptyEl.hidden = false;
        }
        pageEl.textContent = '0 / 0';
        prevBtn.disabled = true;
        nextBtn.disabled = true;
    }

    function open() {
        trigger = openBtn;
        modal.hidden = false;
        mask.hidden = false;
        document.body.classList.add('hl-drawer-open');
        load();
        closeBtn.focus();
    }

    function close() {
        modal.hidden = true;
        mask.hidden = true;
        document.body.classList.remove('hl-drawer-open');
        if (trigger) {
            trigger.focus();
            trigger = null;
        }
    }

    if (openBtn) {
        openBtn.addEventListener('click', open);
    }
    closeBtn.addEventListener('click', close);
    mask.addEventListener('click', close);
    modal.addEventListener('click', function (event) {
        // 点击弹层空白处等价于点击遮罩
        if (event.target === modal) {
            close();
        }
    });
    prevBtn.addEventListener('click', function () {
        if (index > 0) {
            index--;
            render();
        }
    });
    nextBtn.addEventListener('click', function () {
        if (index < cards.length - 1) {
            index++;
            render();
        }
    });
    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && !modal.hidden) {
            close();
        }
    });
})();
