/**
 * 全宽列表 + 右侧抽屉编辑。
 * 页面结构：带 data-editor-drawer 的 .admin-dish-grid，第一个子元素作为抽屉面板。
 * 触发方式：?new=1 打开空白表单；?editId=… 或服务端 data-auto-open="true" 自动打开。
 */
(function () {
    'use strict';

    var grid = document.querySelector('[data-editor-drawer]');
    if (!grid || !grid.firstElementChild) {
        return;
    }

    var panel = grid.firstElementChild;
    var params = new URLSearchParams(window.location.search);
    var autoOpen = grid.getAttribute('data-auto-open') === 'true' || params.has('new');

    var backdrop = document.createElement('div');
    backdrop.className = 'editor-backdrop';

    var bar = document.createElement('div');
    bar.className = 'editor-drawer-bar';
    bar.innerHTML = '<span>编辑</span>' +
        '<button type="button" class="editor-drawer-close" aria-label="关闭编辑面板">关闭</button>';

    document.body.appendChild(backdrop);
    panel.insertBefore(bar, panel.firstChild);

    function open() {
        grid.classList.add('is-open');
        backdrop.classList.add('is-open');
        document.body.classList.add('editor-drawer-open');
        var field = panel.querySelector('input:not([type="hidden"]):not([disabled]), select:not([disabled]), textarea');
        if (field) {
            window.setTimeout(function () {
                field.focus({ preventScroll: true });
            }, 180);
        }
    }

    function close() {
        grid.classList.remove('is-open');
        backdrop.classList.remove('is-open');
        document.body.classList.remove('editor-drawer-open');
        if (params.has('new') || params.has('editId')) {
            params.delete('new');
            params.delete('editId');
            var query = params.toString();
            window.history.replaceState(null, '',
                window.location.pathname + (query ? '?' + query : ''));
        }
    }

    bar.querySelector('.editor-drawer-close').addEventListener('click', close);
    backdrop.addEventListener('click', close);
    document.addEventListener('keydown', function (event) {
        if (event.key === 'Escape' && grid.classList.contains('is-open')) {
            close();
        }
    });

    if (autoOpen) {
        open();
    }
})();
