/**
 * M13 搭子圈交互：发布表单标签计数、新标签申请、详情页申请/审批/站内信。
 * 全部走 fetch + 表单编码，符合 CSP（无内联脚本）。
 */
(function () {
    'use strict';

    function postForm(url, data) {
        return fetch(url, {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
            body: new URLSearchParams(data)
        }).then(function (resp) {
            return resp.json();
        });
    }

    function setBusy(btn, busy, text) {
        if (!btn) {
            return;
        }
        btn.disabled = busy;
        if (busy) {
            btn.setAttribute('data-origin-text', btn.textContent);
            btn.textContent = text || '处理中…';
        } else if (btn.getAttribute('data-origin-text')) {
            btn.textContent = btn.getAttribute('data-origin-text');
        }
    }

    /* ---------- 发布表单：时间最小值 + 标签 3~5 计数 ---------- */
    var form = document.querySelector('[data-buddy-form]');
    if (form) {
        var timeInput = form.querySelector('#startTime');
        if (timeInput && !timeInput.value) {
            var soon = new Date(Date.now() + 30 * 60 * 1000);
            soon.setSeconds(0, 0);
            var pad = function (n) {
                return (n < 10 ? '0' : '') + n;
            };
            var local = soon.getFullYear() + '-' + pad(soon.getMonth() + 1) + '-' + pad(soon.getDate())
                + 'T' + pad(soon.getHours()) + ':' + pad(soon.getMinutes());
            timeInput.value = local;
            timeInput.min = local;
        }
        var checks = form.querySelectorAll('[data-tag-check]');
        var counter = form.querySelector('[data-tag-count]');
        var submit = form.querySelector('[data-buddy-submit]');

        var refresh = function () {
            var count = 0;
            checks.forEach(function (item) {
                if (item.checked) {
                    count++;
                }
            });
            var ok = count >= 3 && count <= 5;
            if (counter) {
                counter.textContent = '已选 ' + count + ' 个，需 3~5 个';
                counter.classList.toggle('form-hint-error', !ok);
            }
            if (submit) {
                submit.disabled = !ok;
            }
        };
        checks.forEach(function (item) {
            item.addEventListener('change', refresh);
        });
        refresh();
    }

    /* ---------- 申请新标签 ---------- */
    var tagForm = document.querySelector('[data-tag-apply-form]');
    if (tagForm) {
        tagForm.addEventListener('submit', function (event) {
            event.preventDefault();
            var msg = tagForm.querySelector('[data-tag-apply-msg]')
                || document.querySelector('[data-tag-apply-msg]');
            var button = tagForm.querySelector('button[type=submit]');
            setBusy(button, true, '提交中…');
            postForm(tagForm.action, new FormData(tagForm)).then(function (res) {
                if (res.code === 0) {
                    if (msg) {
                        msg.textContent = '已提交，管理员审核通过后即可选择。';
                        msg.classList.remove('form-hint-error');
                    }
                    tagForm.reset();
                } else if (msg) {
                    msg.textContent = res.msg;
                    msg.classList.add('form-hint-error');
                }
                setBusy(button, false);
            }).catch(function () {
                if (msg) {
                    msg.textContent = '网络异常，请稍后重试';
                }
                setBusy(button, false);
            });
        });
    }

    /* ---------- 详情页：申请 / 审批 / 站内信 ---------- */
    var root = document.querySelector('[data-buddy-detail]');
    if (!root) {
        return;
    }
    var ctx = root.getAttribute('data-ctx') || '';
    var postId = root.getAttribute('data-post-id');

    var applyForm = root.querySelector('[data-apply-form]');
    if (applyForm) {
        applyForm.addEventListener('submit', function (event) {
            event.preventDefault();
            var button = applyForm.querySelector('button[type=submit]');
            var message = applyForm.querySelector('[name=message]').value;
            setBusy(button, true, '提交中…');
            postForm(ctx + '/api/buddy/' + postId + '/apply', {message: message}).then(function (res) {
                if (res.code === 0) {
                    window.location.reload();
                } else {
                    window.alert(res.msg);
                    setBusy(button, false);
                }
            }).catch(function () {
                window.alert('网络异常，请稍后重试');
                setBusy(button, false);
            });
        });
    }

    root.querySelectorAll('[data-apply-audit]').forEach(function (button) {
        button.addEventListener('click', function () {
            var applyId = button.getAttribute('data-apply-id');
            var approve = button.getAttribute('data-approve') === 'true';
            setBusy(button, true, approve ? '通过中…' : '拒绝中…');
            postForm(ctx + '/api/buddy/' + postId + '/apply/' + applyId + '/audit',
                {approve: approve}).then(function (res) {
                if (res.code === 0) {
                    window.location.reload();
                } else {
                    window.alert(res.msg);
                    setBusy(button, false);
                }
            }).catch(function () {
                window.alert('网络异常，请稍后重试');
                setBusy(button, false);
            });
        });
    });

    var messageForm = root.querySelector('[data-message-form]');
    if (messageForm) {
        messageForm.addEventListener('submit', function (event) {
            event.preventDefault();
            var button = messageForm.querySelector('button[type=submit]');
            var toUserId = messageForm.querySelector('[name=toUserId]').value;
            var content = messageForm.querySelector('[name=content]').value;
            setBusy(button, true, '发送中…');
            postForm(ctx + '/api/buddy/' + postId + '/message',
                {toUserId: toUserId, content: content}).then(function (res) {
                if (res.code === 0) {
                    window.location.reload();
                } else {
                    window.alert(res.msg);
                    setBusy(button, false);
                }
            }).catch(function () {
                window.alert('网络异常，请稍后重试');
                setBusy(button, false);
            });
        });
    }
})();
