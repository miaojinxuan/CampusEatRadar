/*
 * 干饭日历：个人中心月历卡。
 * 只读 /api/highlight/meal-calendar（仅本人数据），点击某天打开抽屉/Sheet。
 */
(function () {
    'use strict';

    var root = document.querySelector('[data-hl-calendar]');
    if (!root) {
        return;
    }
    var grid = root.querySelector('[data-hl-cal-grid]');
    var summary = root.querySelector('[data-hl-cal-summary]');
    var drawer = root.querySelector('[data-hl-cal-drawer]');
    var mask = root.querySelector('[data-hl-cal-mask]');
    var title = root.querySelector('[data-hl-cal-title]');
    var body = root.querySelector('[data-hl-cal-body]');
    var closeBtn = root.querySelector('[data-hl-cal-close]');
    var ctx = root.getAttribute('data-ctx') || '';
    var trigger = null;

    function el(tag, className) {
        var node = document.createElement(tag);
        if (className) {
            node.className = className;
        }
        return node;
    }

    function pad(value) {
        return value < 10 ? '0' + value : String(value);
    }

    function displayDate(date) {
        var parts = date.split('-');
        if (parts.length < 3) {
            return date;
        }
        return parts[1] + '月' + parts[2] + '日';
    }

    function setSummary(data) {
        if (!summary) {
            return;
        }
        if (!data || !data.activeDays) {
            summary.textContent = '这个月还没有记录，再记几次就有日历。';
            return;
        }
        summary.textContent = '本月干饭 ' + data.activeDays + ' 天 · 连续 '
            + data.currentStreak + ' 天 · 共记 ' + data.mealCount + ' 餐';
    }

    function renderGrid(data) {
        grid.textContent = '';
        if (!data || !data.days || !data.days.length) {
            var empty = el('p', 'hl-empty');
            empty.textContent = '日历数据暂时不可用。';
            grid.appendChild(empty);
            return;
        }

        var parts = data.month.split('-');
        var year = parseInt(parts[0], 10);
        var month = parseInt(parts[1], 10);
        // 周一为一周第一天：getDay() 0=周日 → 偏移 6
        var offset = (new Date(year, month - 1, 1).getDay() + 6) % 7;
        for (var i = 0; i < offset; i++) {
            grid.appendChild(el('span', 'hl-cal-blank'));
        }

        var today = new Date();
        var todayKey = today.getFullYear() + '-' + pad(today.getMonth() + 1) + '-' + pad(today.getDate());

        for (var j = 0; j < data.days.length; j++) {
            var day = data.days[j];
            var cell = el('button', 'hl-cal-day heat-' + day.heat);
            cell.type = 'button';
            cell.textContent = String(day.dayOfMonth);
            cell.setAttribute('data-date', day.date);
            if (day.heat > 0) {
                cell.title = day.date + '：记餐 ' + day.mealCnt + ' 次';
                cell.addEventListener('click', openDrawer);
            } else if (day.date > todayKey) {
                cell.disabled = true;
                cell.classList.add('is-future');
            } else {
                cell.addEventListener('click', openDrawer);
            }
            grid.appendChild(cell);
        }
    }

    function openDrawer() {
        trigger = this;
        var date = trigger.getAttribute('data-date') || '';
        var day = findDay(date);
        title.textContent = displayDate(date) + ' 的记录';
        body.textContent = '';

        if (!day || day.heat === 0) {
            var p = el('p', 'hl-empty');
            p.textContent = '这天还没有记录。';
            body.appendChild(p);
        } else {
            body.appendChild(row('记餐', day.mealCnt, '次'));
            body.appendChild(row('写评价', day.reviewCnt, '条'));
            body.appendChild(row('摇中后确认吃过', day.pickCnt, '次'));
        }

        drawer.hidden = false;
        mask.hidden = false;
        document.body.classList.add('hl-drawer-open');
        closeBtn.focus();
    }

    function row(label, count, unit) {
        var item = el('div', 'hl-cal-row');
        var name = el('span', 'hl-cal-row-label');
        name.textContent = label;
        var value = el('strong');
        value.textContent = count + ' ' + unit;
        item.appendChild(name);
        item.appendChild(value);
        return item;
    }

    function findDay(date) {
        if (!currentData || !currentData.days) {
            return null;
        }
        for (var i = 0; i < currentData.days.length; i++) {
            if (currentData.days[i].date === date) {
                return currentData.days[i];
            }
        }
        return null;
    }

    function closeDrawer() {
        drawer.hidden = true;
        mask.hidden = true;
        document.body.classList.remove('hl-drawer-open');
        if (trigger) {
            trigger.focus();
            trigger = null;
        }
    }

    var currentData = null;

    if (closeBtn) {
        closeBtn.addEventListener('click', closeDrawer);
    }
    if (mask) {
        mask.addEventListener('click', closeDrawer);
    }
    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && drawer && !drawer.hidden) {
            closeDrawer();
        }
    });

    fetch(ctx + '/api/highlight/meal-calendar', {credentials: 'same-origin'})
        .then(function (res) {
            return res.json();
        })
        .then(function (json) {
            if (json && json.code === 0) {
                currentData = json.data;
                setSummary(currentData);
                renderGrid(currentData);
            } else {
                if (summary) {
                    summary.textContent = '登录后才能查看你的干饭日历。';
                }
            }
        })
        .catch(function () {
            if (summary) {
                summary.textContent = '日历暂时加载失败，晚点再看。';
            }
        });
})();
