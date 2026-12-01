/*
 * 收藏交互：详情页收藏按钮 + 列表/收藏页心形按钮。
 * 策略：点击立即改视觉（乐观更新），失败回滚并提示；取消收藏后 3 秒内可撤销。
 * CSP 只允许外置脚本。
 */
(function () {
    'use strict';

    var buttons = document.querySelectorAll('.fav-btn[data-dish-id], .card-fav[data-dish-id]');
    if (!buttons.length) {
        return;
    }

    Array.prototype.forEach.call(buttons, bind);

    function bind(btn) {
        btn.addEventListener('click', function (event) {
            event.preventDefault();
            event.stopPropagation();
            if (btn.getAttribute('data-busy') === '1') {
                return;
            }

            var ctx = btn.getAttribute('data-ctx') || '';
            var dishId = btn.getAttribute('data-dish-id');
            var wasOn = btn.getAttribute('data-fav') === '1';
            var next = !wasOn;
            var card = btn.closest ? btn.closest('.dish-card-wrap') : null;

            paint(btn, next);
            btn.setAttribute('data-busy', '1');

            request(ctx, dishId, next).then(function (ok) {
                if (!ok) {
                    paint(btn, wasOn);
                    showToast('收藏失败，请重试', null, null);
                    return;
                }
                if (next) {
                    return;
                }
                // 取消成功：收藏页把卡片暂时移除，详情/列表只保留未选中状态
                var onFavoritesPage = btn.getAttribute('data-favorites-page') === '1';
                if (card && onFavoritesPage) {
                    card.classList.add('is-removed');
                }
                showToast('已取消收藏', '撤销', function () {
                    request(ctx, dishId, true).then(function (restored) {
                        if (!restored) {
                            showToast('撤销失败，请重试', null, null);
                            return;
                        }
                        paint(btn, true);
                        if (card) {
                            card.classList.remove('is-removed');
                        }
                        hideToast();
                    });
                });
            }).then(function () {
                btn.setAttribute('data-busy', '0');
            });
        });
    }

    /* 返回 Promise<boolean>：true 表示服务端状态与期望一致。 */
    function request(ctx, dishId, favorited) {
        return fetch(ctx + '/api/fav/' + encodeURIComponent(dishId), {
            method: favorited ? 'POST' : 'DELETE',
            credentials: 'same-origin',
            headers: {'Accept': 'application/json'}
        }).then(function (res) {
            if (res.status === 401) {
                window.location.href = ctx + '/login?redirect='
                    + encodeURIComponent(window.location.pathname + window.location.search);
                return false;
            }
            return res.json().then(function (json) {
                return json.code === 0 && json.data === favorited;
            });
        }).catch(function () {
            return false;
        });
    }

    function paint(btn, on) {
        btn.setAttribute('data-fav', on ? '1' : '0');
        btn.setAttribute('aria-pressed', on ? 'true' : 'false');
        btn.setAttribute('aria-label', on ? '取消收藏' : '收藏');
        btn.setAttribute('title', on ? '取消收藏' : '收藏');
        if (on) {
            btn.classList.add('is-on');
        } else {
            btn.classList.remove('is-on');
        }
        var text = btn.querySelector('.fav-text');
        if (text) {
            text.textContent = on ? '已收藏' : '收藏';
        }
    }

    var toastEl = null;
    var toastTimer = null;

    function showToast(message, actionText, onAction) {
        hideToast();
        var el = document.createElement('div');
        el.className = 'fav-undo';
        el.setAttribute('role', 'status');

        var span = document.createElement('span');
        span.textContent = message;
        el.appendChild(span);

        if (actionText && onAction) {
            var action = document.createElement('button');
            action.type = 'button';
            action.className = 'fav-undo-btn';
            action.textContent = actionText;
            action.addEventListener('click', onAction);
            el.appendChild(action);
        }

        document.body.appendChild(el);
        toastEl = el;
        toastTimer = setTimeout(hideToast, actionText ? 3000 : 2400);
    }

    function hideToast() {
        if (toastTimer) {
            clearTimeout(toastTimer);
            toastTimer = null;
        }
        if (toastEl && toastEl.parentNode) {
            toastEl.parentNode.removeChild(toastEl);
        }
        toastEl = null;
    }
})();
