/** 商家工作台交互：移动端侧边栏、退出确认等轻量逻辑。 */
(function () {
    'use strict';

    var body = document.body;
    var button = document.getElementById('merchantMenuBtn');
    if (button) {
        button.addEventListener('click', function () {
            body.classList.toggle('menu-open');
        });
    }

    // 点击侧边栏外部时收起移动端菜单
    document.addEventListener('click', function (event) {
        if (!body.classList.contains('menu-open')) {
            return;
        }
        var sidebar = document.querySelector('.merchant-sidebar');
        if (sidebar && !sidebar.contains(event.target) && event.target !== button) {
            body.classList.remove('menu-open');
        }
    });
})();
