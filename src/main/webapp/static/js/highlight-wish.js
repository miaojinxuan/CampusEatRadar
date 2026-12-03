/*
 * 许愿池榜单：读取只读接口 /api/highlight/wish-board。
 * portal 默认折叠 Top3，可展开；merchant / admin 固定展示 Top5。
 */
(function () {
    'use strict';

    var root = document.querySelector('[data-hl-wish]');
    if (!root) {
        return;
    }
    var body = root.querySelector('[data-hl-wish-body]');
    var toggle = root.querySelector('[data-hl-wish-toggle]');
    if (!body) {
        return;
    }
    var ctx = root.getAttribute('data-ctx') || '';
    var scope = root.getAttribute('data-scope') || 'portal';
    var collapsedLimit = scope === 'portal' ? 3 : 5;
    var expandedLimit = scope === 'portal' ? 10 : 5;
    var expanded = false;
    var data = null;

    function el(tag, className, text) {
        var node = document.createElement(tag);
        if (className) {
            node.className = className;
        }
        if (text != null) {
            node.textContent = text;
        }
        return node;
    }

    function column(title, items, limit, linkDish) {
        if (!items || !items.length) {
            return null;
        }
        var col = el('div', 'hl-wish-col');
        col.appendChild(el('h3', null, title));
        var list = el('ol', 'hl-wish-list');
        items.slice(0, limit).forEach(function (item, index) {
            var li = el('li', 'hl-wish-item');
            li.appendChild(el('span', 'hl-wish-rank', String(index + 1)));
            var main = el('div', 'hl-wish-main');
            if (linkDish && item.id) {
                var link = el('a', null, item.name);
                link.href = ctx + '/dish/' + item.id;
                main.appendChild(link);
            } else {
                main.appendChild(el('strong', null, item.name));
            }
            if (item.extra) {
                main.appendChild(el('small', null, item.extra));
            }
            li.appendChild(main);
            li.appendChild(el('span', 'hl-wish-count', String(item.count)));
            list.appendChild(li);
        });
        col.appendChild(list);
        return col;
    }

    function render() {
        if (!data) {
            return;
        }
        body.textContent = '';
        if (!data.total) {
            body.appendChild(el('p', 'hl-empty',
                scope === 'merchant' ? '暂时没有学生许愿，继续做好吃的吧。' : '还没有许愿，去漂流瓶投一个吧。'));
            if (toggle) {
                toggle.hidden = true;
            }
            return;
        }
        body.appendChild(el('p', 'hl-wish-summary',
            '近 30 天共收到 ' + data.total + ' 个审核通过的愿望'));

        var limit = expanded ? expandedLimit : collapsedLimit;
        var grid = el('div', 'hl-wish-grid');
        var sections = [
            column('菜品', data.dishes, limit, true),
            column('档口', data.stalls, limit, false),
            column('食堂', data.canteens, limit, false),
            column('需求标签', data.tags, expanded ? 10 : 6, false)
        ];
        sections.forEach(function (section) {
            if (section) {
                grid.appendChild(section);
            }
        });
        body.appendChild(grid);

        if (toggle) {
            var canExpand = scope === 'portal'
                && ((data.dishes && data.dishes.length > collapsedLimit)
                    || (data.stalls && data.stalls.length > collapsedLimit)
                    || (data.canteens && data.canteens.length > collapsedLimit));
            toggle.hidden = !canExpand;
            toggle.textContent = expanded ? '收起榜单' : '查看完整榜单';
        }
    }

    function load() {
        fetch(ctx + '/api/highlight/wish-board?scope=' + encodeURIComponent(scope) + '&days=30', {
            method: 'GET',
            credentials: 'same-origin',
            headers: {'Accept': 'application/json'}
        }).then(function (res) {
            return res.json();
        }).then(function (json) {
            if (json && json.code === 0) {
                data = json.data || {total: 0};
                render();
            } else {
                body.textContent = '';
                body.appendChild(el('p', 'hl-empty', '许愿榜暂时加载不了，稍后再试。'));
            }
        }).catch(function () {
            body.textContent = '';
            body.appendChild(el('p', 'hl-empty', '许愿榜暂时加载不了，稍后再试。'));
        });
    }

    if (toggle) {
        toggle.addEventListener('click', function () {
            expanded = !expanded;
            render();
        });
    }
    load();
})();
