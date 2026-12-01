/*
 * 邀请码生成页：管理员码与食堂商家码共用一套生成/展示逻辑。
 * 页面约定：每个生成器提供按钮、有效期下拉、结果容器、码输入框、说明与复制按钮。
 * CSP 只允许外置脚本。
 */
(function () {
    'use strict';

    setup({
        btnId: 'inviteGenerateBtn',
        ttlId: 'inviteTtl',
        resultId: 'inviteResult',
        codeId: 'inviteCode',
        metaId: 'inviteMeta',
        copyId: 'inviteCopyBtn',
        errorId: 'inviteError',
        url: '/api/admin/invite/generate',
        extraBody: function () {
            return '';
        },
        metaText: function (data) {
            return '有效期至 ' + data.expireAtText
                + ' · 批次 ' + data.batch
                + ' · 签发人 ' + data.issuerId;
        }
    });

    setup({
        btnId: 'canteenInviteGenerateBtn',
        ttlId: 'canteenInviteTtl',
        resultId: 'canteenInviteResult',
        codeId: 'canteenInviteCode',
        metaId: 'canteenInviteMeta',
        copyId: 'canteenInviteCopyBtn',
        errorId: 'canteenInviteError',
        url: '/api/admin/invite/canteen/generate',
        extraBody: function () {
            var select = document.getElementById('canteenInviteCanteen');
            return select ? '&canteenId=' + encodeURIComponent(select.value) : '';
        },
        metaText: function (data) {
            return '食堂 ' + (data.canteenName || ('#' + data.canteenId))
                + ' · 有效期至 ' + data.expireAtText
                + ' · 批次 ' + data.batch;
        }
    });

    function setup(config) {
        var btn = document.getElementById(config.btnId);
        if (!btn) {
            return;
        }
        var ctx = btn.getAttribute('data-ctx') || '';
        var ttlSelect = document.getElementById(config.ttlId);
        var resultBox = document.getElementById(config.resultId);
        var codeInput = document.getElementById(config.codeId);
        var meta = document.getElementById(config.metaId);
        var copyBtn = document.getElementById(config.copyId);
        var errorBox = document.getElementById(config.errorId);

        btn.addEventListener('click', function () {
            var ttl = ttlSelect ? ttlSelect.value : '24';
            btn.disabled = true;
            hideError();

            fetch(ctx + config.url, {
                method: 'POST',
                credentials: 'same-origin',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: 'ttlHours=' + encodeURIComponent(ttl) + config.extraBody()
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
                if (!codeInput.value) {
                    return;
                }
                if (navigator.clipboard && navigator.clipboard.writeText) {
                    navigator.clipboard.writeText(codeInput.value).then(function () {
                        copyBtn.textContent = '已复制';
                        setTimeout(function () {
                            copyBtn.textContent = '复制';
                        }, 1500);
                    }).catch(selectCode);
                } else {
                    selectCode();
                }
            });
        }

        function show(data) {
            codeInput.value = data.code;
            meta.textContent = config.metaText(data);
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
    }
})();
