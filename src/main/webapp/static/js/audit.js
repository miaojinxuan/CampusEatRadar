/*
 * 审核页快捷键：A 通过当前第一条，R 聚焦驳回理由。
 * 输入框内不劫持按键，避免影响正常输入。
 */
(function () {
    'use strict';

    var cards = document.querySelectorAll('.audit-card');
    if (!cards.length) {
        return;
    }
    var first = cards[0];

    document.addEventListener('keydown', function (event) {
        // 组合键与输入控件内不劫持，避免影响正常输入。
        if (event.ctrlKey || event.metaKey || event.altKey) {
            return;
        }
        var target = event.target;
        var tag = target && target.tagName ? target.tagName : '';
        if (tag === 'INPUT' || tag === 'TEXTAREA' || tag === 'SELECT' || target.isContentEditable) {
            return;
        }

        var key = (event.key || '').toLowerCase();
        if (key === 'a') {
            // A：提交第一条卡片的通过表单。
            var approve = first.querySelector('.approve-form button[type="submit"]');
            if (approve) {
                event.preventDefault();
                approve.click();
            }
        } else if (key === 'r') {
            // R：聚焦第一条的驳回理由输入框。
            var reason = first.querySelector('.reject-form input[name="reason"]');
            if (reason) {
                event.preventDefault();
                reason.focus();
            }
        }
    });
})();
