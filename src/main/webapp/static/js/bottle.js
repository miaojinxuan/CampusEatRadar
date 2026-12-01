/**
 * M15 漂流瓶：换一批、字数统计、标签最多 3 个。
 * CSP 禁止内联脚本，逻辑统一外置。
 */
(function () {
    'use strict';

    function refreshBottles() {
        var button = document.getElementById('bottleRefresh');
        if (!button) {
            return;
        }
        var ctx = button.getAttribute('data-ctx') || '';
        button.addEventListener('click', function () {
            if (button.disabled) {
                return;
            }
            button.disabled = true;
            button.textContent = '正在打捞...';
            fetch(ctx + '/api/bottle/refresh', {
                method: 'POST',
                credentials: 'same-origin',
                headers: { 'X-Requested-With': 'XMLHttpRequest' }
            }).then(function (res) {
                return res.json();
            }).then(function (json) {
                if (json && json.code === 0) {
                    window.location.reload();
                    return;
                }
                window.alert((json && json.msg) || '换一批失败，请稍后再试');
                button.disabled = false;
                button.textContent = '换一批';
            }).catch(function () {
                window.alert('网络异常，请稍后再试');
                button.disabled = false;
                button.textContent = '换一批';
            });
        });
    }

    function countContent() {
        var textarea = document.getElementById('bottleContent');
        var counter = document.getElementById('bottleCount');
        if (!textarea || !counter) {
            return;
        }
        var update = function () {
            counter.textContent = String(textarea.value.length);
        };
        textarea.addEventListener('input', update);
        update();
    }

    function limitTags() {
        var boxes = document.querySelectorAll('[data-bottle-tag]');
        if (!boxes.length) {
            return;
        }
        Array.prototype.forEach.call(boxes, function (box) {
            box.addEventListener('change', function () {
                var checked = document.querySelectorAll('[data-bottle-tag]:checked');
                if (checked.length > 3) {
                    box.checked = false;
                    window.alert('标签最多选择 3 个');
                }
            });
        });
    }

    function boot() {
        refreshBottles();
        countContent();
        limitTags();
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', boot);
    } else {
        boot();
    }
})();
