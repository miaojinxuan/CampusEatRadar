/*
 * 口味邻居：读取只读接口 /api/highlight/taste-neighbors，渲染相似同学卡片。
 * 只展示昵称、人格、相似度、共同菜品与公开标签，不展示隐私字段。
 */
(function () {
    'use strict';

    var root = document.querySelector('[data-hl-neighbors]');
    if (!root) {
        return;
    }
    var list = root.querySelector('[data-hl-neighbor-list]');
    if (!list) {
        return;
    }
    var ctx = root.getAttribute('data-ctx') || '';
    var LIMIT = 3;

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

    function empty(text) {
        list.textContent = '';
        list.appendChild(el('p', 'hl-empty', text));
    }

    function render(items) {
        list.textContent = '';
        if (!items || !items.length) {
            empty('再吃几次就能匹配到口味邻居，先去评价几道菜吧。');
            return;
        }
        items.forEach(function (item) {
            var card = el('article', 'hl-neighbor-card');

            var head = el('div', 'hl-neighbor-head');
            var name = item.nickname || '匿名同学';
            var avatar = el('span', 'hl-neighbor-avatar', name.slice(0, 1));
            var info = el('div', 'hl-neighbor-who');
            info.appendChild(el('strong', null, name));
            if (item.personaName) {
                info.appendChild(el('small', null, item.personaName));
            }
            head.appendChild(avatar);
            head.appendChild(info);
            head.appendChild(el('span', 'hl-neighbor-score', item.similarity + '%'));
            card.appendChild(head);

            if (item.commonDishes && item.commonDishes.length) {
                card.appendChild(el('p', 'hl-neighbor-common',
                    '共同喜欢：' + item.commonDishes.join('、')));
            } else {
                card.appendChild(el('p', 'hl-neighbor-common hl-muted',
                    '还没有共同菜品，口味方向很接近。'));
            }

            if (item.publicTags && item.publicTags.length) {
                var tags = el('div', 'hl-neighbor-tags');
                item.publicTags.forEach(function (tag) {
                    tags.appendChild(el('span', 'hl-tag', tag));
                });
                card.appendChild(tags);
            }

            var link = el('a', 'btn btn-ghost btn-sm', '发起饭搭子');
            link.href = ctx + '/buddy/new?with=' + encodeURIComponent(item.userId);
            card.appendChild(link);
            list.appendChild(card);
        });

        if (items.length < LIMIT) {
            list.appendChild(el('p', 'hl-empty hl-neighbor-more',
                '再吃几次就能匹配到更多口味邻居。'));
        }
    }

    fetch(ctx + '/api/highlight/taste-neighbors?limit=' + LIMIT, {
        method: 'GET',
        credentials: 'same-origin',
        headers: {'Accept': 'application/json'}
    }).then(function (res) {
        return res.json();
    }).then(function (json) {
        if (json && json.code === 0) {
            render(json.data);
        } else {
            empty('口味邻居暂时匹配不了，稍后再试。');
        }
    }).catch(function () {
        empty('口味邻居暂时匹配不了，稍后再试。');
    });
})();
