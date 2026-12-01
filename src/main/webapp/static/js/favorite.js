/*
 * 详情页收藏按钮：乐观更新，失败回滚；未登录由后端 401 兜底跳登录。
 * CSP 只允许外置脚本。
 */
(function () {
    'use strict';

    var btn = document.querySelector('.fav-btn');
    if (!btn) {
        return;
    }

    btn.addEventListener('click', function () {
        if (btn.getAttribute('data-busy') === '1') {
            return;
        }
        var ctx = btn.getAttribute('data-ctx') || '';
        var dishId = btn.getAttribute('data-dish-id');
        var wasOn = btn.getAttribute('data-fav') === '1';
        var next = !wasOn;

        paint(btn, next);
        btn.setAttribute('data-busy', '1');

        fetch(ctx + '/api/fav/' + dishId, {
            method: next ? 'POST' : 'DELETE',
            credentials: 'same-origin',
            headers: {'Accept': 'application/json'}
        }).then(function (res) {
            if (res.status === 401) {
                window.location.href = ctx + '/login?redirect='
                    + encodeURIComponent(window.location.pathname + window.location.search);
                return null;
            }
            return res.json();
        }).then(function (json) {
            if (!json) {
                return;
            }
            if (json.code === 0 && typeof json.data === 'boolean') {
                paint(btn, json.data);
            } else {
                paint(btn, wasOn);
                alert(json.msg || '操作失败，请稍后再试');
            }
        }).catch(function () {
            paint(btn, wasOn);
            alert('网络异常，请稍后再试');
        }).then(function () {
            btn.setAttribute('data-busy', '0');
        });
    });
})();

function paint(btn, on) {
    btn.setAttribute('data-fav', on ? '1' : '0');
    btn.setAttribute('aria-pressed', on ? 'true' : 'false');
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
