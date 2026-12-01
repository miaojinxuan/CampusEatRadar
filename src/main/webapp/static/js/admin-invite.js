/*
 * 管理员邀请码生成页：调用 /api/admin/invite/generate 展示一次性邀请码。
 * 页面约定：按钮 #inviteGenerateBtn[data-ctx]，有效期 #inviteTtl，
 * 结果容器 #inviteResult、输入框 #inviteCode、说明 #inviteMeta、复制 #inviteCopyBtn。
 * CSP 只允许外置脚本。
 */
(function () {
    'use strict';

    var btn = document.getElementById('inviteGenerateBtn');
    if (!btn) {
        return;
    }

    var ctx = btn.getAttribute('data-ctx') || '';
    var ttlSelect = document.getElementById('inviteTtl');
    var resultBox = document.getElementById('inviteResult');
    var codeInput = document.getElementById('inviteCode');
    var meta = document.getElementById('inviteMeta');
    var copyBtn = document.getElementById('inviteCopyBtn');
    var errorBox = document.getElementById('inviteError');

    btn.addEventListener('click', function () {
        var ttl = ttlSelect ? ttlSelect.value : '24';
        btn.disabled = true;
        hideError();

        fetch(ctx + '/api/admin/invite/generate', {
            method: 'POST',
            credentials: 'same-origin',
            headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
            body: 'ttlHours=' + encodeURIComponent(ttl)
        }).then(function (res) {
            return res.json().then(function (json) {
                return {ok: res.ok, json: json};
            });
        }).then(function (r) {
            if (r.ok && r.json && r.json.code === 0 && r.json.data) {
                show(r.json.data);
            } else {
                showError(r.json && r.json.msg ? r.json.msg : '生成失败，请稍后再试');
            }
        }).catch(function () {
            showError('网络异常，请稍后再试');
        }).then(function () {
            btn.disabled = false;
        });
    });

    if (copyBtn) {
        copyBtn.addEventListener('click', function () {
            var code = codeInput.value;
            if (!code) {
                return;
            }
            if (navigator.clipboard && navigator.clipboard.writeText) {
                navigator.clipboard.writeText(code).then(function () {
                    copyBtn.textContent = '已复制';
                    setTimeout(function () {
                        copyBtn.textContent = '复制';
                    }, 1500);
                }).catch(function () {
                    selectCode();
                });
            } else {
                selectCode();
            }
        });
    }

    function show(data) {
        codeInput.value = data.code;
        meta.textContent = '有效期至 ' + data.expireAtText
            + ' · 批次 ' + data.batch
            + ' · 签发人 ' + data.issuerId;
        resultBox.hidden = false;
    }

    function showError(message) {
        errorBox.textContent = message;
        errorBox.hidden = false;
    }

    function hideError() {
        errorBox.hidden = true;
        errorBox.textContent = '';
    }

    function selectCode() {
        codeInput.focus();
        codeInput.select();
    }
})();
