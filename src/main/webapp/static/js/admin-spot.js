/*
 * 后台宝藏审核：带 data-confirm 的表单先二次确认。
 * 只拦截原生表单提交，不改变请求方式与目标地址。
 */
(function () {
    'use strict';

    var forms = document.querySelectorAll('form[data-confirm]');
    for (var i = 0; i < forms.length; i++) {
        forms[i].addEventListener('submit', function (event) {
            var message = this.getAttribute('data-confirm') || '确认执行该操作？';
            // 取消确认则阻止默认提交，避免误操作。
            if (!window.confirm(message)) {
                event.preventDefault();
            }
        });
    }
})();
