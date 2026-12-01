/*
 * 站内信：未读红点、30 秒轮询补拉、标记已读。
 * 服务端已渲染的通知列表不重复请求；新消息按 seq 增量补到列表顶部。
 */
(function () {
    'use strict';

    var badge = document.querySelector('[data-notice-unread]');
    var ctxHolder = badge && badge.closest ? badge.closest('[data-ctx]') : null;
    var ctx = ctxHolder ? (ctxHolder.getAttribute('data-ctx') || '') : '';
    var seqKey = 'campusNoticeSeq';

    function getSeq() {
        try {
            return parseInt(sessionStorage.getItem(seqKey) || '0', 10) || 0;
        } catch (e) {
            return 0;
        }
    }

    function setSeq(value) {
        try {
            sessionStorage.setItem(seqKey, String(value));
        } catch (e) {
            /* ignore */
        }
    }

    function paint(unread) {
        if (!badge) {
            return;
        }
        // 超过 99 显示 99+，为 0 时隐藏红点。
        if (unread > 0) {
            badge.textContent = unread > 99 ? '99+' : String(unread);
            badge.hidden = false;
        } else {
            badge.textContent = '0';
            badge.hidden = true;
        }
    }

    function request(url, options) {
        var opts = options || {};
        opts.credentials = 'same-origin';
        return fetch(ctx + url, opts).then(function (res) {
            return res.json();
        });
    }

    function refreshUnread() {
        if (!badge) {
            return;
        }
        request('/api/notice/unread').then(function (json) {
            if (json.code === 0) {
                paint(json.data);
            }
        }).catch(function () {
            /* 轮询失败静默，等下一轮 */
        });
    }

    function pull() {
        // 以通知 id 作为游标，只拉新消息；失败静默等下一轮。
        var after = getSeq();
        request('/api/notice/pull?afterSeq=' + after + '&limit=20').then(function (json) {
            if (json.code !== 0 || !json.data || !json.data.length) {
                return;
            }
            var max = after;
            for (var i = 0; i < json.data.length; i++) {
                if (json.data[i].id > max) {
                    max = json.data[i].id;
                }
            }
            setSeq(max);
            renderPulled(json.data);
            refreshUnread();
        }).catch(function () {
            /* 补拉失败静默，下一轮重试 */
        });
    }

    function renderPulled(items) {
        var list = document.querySelector('.notice-center-list');
        if (!list) {
            return;
        }
        // 逆序插到列表头，保证最新消息在最上方。
        for (var i = items.length - 1; i >= 0; i--) {
            var item = items[i];
            var article = document.createElement('article');
            article.className = 'notice-center-item is-unread';

            var head = document.createElement('div');
            head.className = 'notice-center-head';

            var chip = document.createElement('span');
            chip.className = 'chip';
            chip.textContent = item.typeDesc || '系统';

            var title = document.createElement('strong');
            title.textContent = item.title || '';

            var time = document.createElement('time');
            time.className = 'muted';
            time.textContent = item.createTime || '';

            head.appendChild(chip);
            head.appendChild(title);
            head.appendChild(time);

            var content = document.createElement('p');
            content.textContent = item.content || '';

            article.appendChild(head);
            article.appendChild(content);
            list.insertBefore(article, list.firstChild);
        }
    }

    var readAll = document.querySelector('[data-notice-read-all]');
    if (readAll) {
        readAll.addEventListener('click', function () {
            request('/api/notice/read', {method: 'POST'}).then(function (json) {
                if (json.code === 0) {
                    paint(json.data);
                    // 全部已读后同步移除未读样式与单条已读按钮。
                    var items = document.querySelectorAll('.notice-center-item.is-unread');
                    for (var i = 0; i < items.length; i++) {
                        items[i].classList.remove('is-unread');
                        var btn = items[i].querySelector('[data-notice-id]');
                        if (btn) {
                            btn.parentNode.removeChild(btn);
                        }
                    }
                    readAll.parentNode.removeChild(readAll);
                }
            }).catch(function () {
                /* ignore */
            });
        });
    }

    var readButtons = document.querySelectorAll('[data-notice-id]');
    for (var i = 0; i < readButtons.length; i++) {
        readButtons[i].addEventListener('click', function () {
            var btn = this;
            var id = btn.getAttribute('data-notice-id');
            request('/api/notice/read', {
                method: 'POST',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: 'id=' + encodeURIComponent(id)
            }).then(function (json) {
                if (json.code === 0) {
                    paint(json.data);
                    var item = btn.closest('.notice-center-item');
                    if (item) {
                        item.classList.remove('is-unread');
                    }
                    btn.parentNode.removeChild(btn);
                }
            }).catch(function () {
                /* ignore */
            });
        });
    }

    if (badge) {
        pull();
        refreshUnread();
        // 30 秒轮询补拉 + 刷未读，兼顾实时性与服务端负载。
        setInterval(function () {
            pull();
            refreshUnread();
        }, 30000);
    }
})();

/*
 * 离线提示：断网时顶部显示提示条，恢复后短暂提示再收起。
 * 全部通过 class 控制样式，兼容 CSP（不写内联样式）。
 * 提示条由脚本动态创建并挂到 body，避免每个页面重复写 DOM。
 */
(function () {
    'use strict';

    var banner = document.createElement('div');
    banner.className = 'offline-banner';
    banner.setAttribute('role', 'status');
    banner.setAttribute('aria-live', 'polite');
    banner.hidden = true;

    var text = document.createElement('span');
    banner.appendChild(text);

    function mount() {
        if (banner.parentNode) {
            return;
        }
        if (document.body) {
            document.body.appendChild(banner);
        } else {
            document.addEventListener('DOMContentLoaded', mount);
        }
    }

    function show(message, tone) {
        text.textContent = message;
        banner.className = 'offline-banner' + (tone ? ' is-' + tone : '');
        banner.hidden = false;
    }

    function hide() {
        banner.hidden = true;
    }

    var timer = null;

    function offline() {
        if (timer) {
            clearTimeout(timer);
            timer = null;
        }
        show('网络已断开，部分内容可能无法加载', 'offline');
    }

    function online() {
        if (banner.hidden) {
            return;
        }
        show('网络已恢复', 'online');
        // 恢复提示展示 2 秒后自动收起。
        timer = setTimeout(hide, 2000);
    }

    mount();
    if (!navigator.onLine) {
        offline();
    }
    window.addEventListener('offline', offline);
    window.addEventListener('online', online);
})();
