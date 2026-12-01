/*
 * 校外宝藏：详情投票、投稿图片上传、提交前查重。
 * 全部使用外置脚本，兼容 CSP。
 * 约束：请求统一带 credentials: same-origin；图片最多 3 张、上传前先压缩；
 *       查重输入 400ms 防抖，提交时再按 url 数量兜底校验。
 */
(function () {
    'use strict';

    // 统一补 credentials，避免同源会话 Cookie 丢失。
    function request(ctx, url, options) {
        var opts = options || {};
        opts.credentials = 'same-origin';
        return fetch(ctx + url, opts);
    }

    // 登录后回到当前页（保留原始 query）。
    function redirectLogin(ctx) {
        var target = window.location.pathname + window.location.search;
        window.location.href = ctx + '/login?redirect=' + encodeURIComponent(target);
    }

    /* ===== 详情页投票 ===== */
    var voteBox = document.querySelector('.spot-vote-actions');
    if (voteBox) {
        var ctx = voteBox.getAttribute('data-ctx') || '';
        var spotId = voteBox.getAttribute('data-spot-id');
        var buttons = voteBox.querySelectorAll('[data-vote]');
        var hint = document.getElementById('voteHint');

        // 投票态以服务端返回的 myVote 为准，避免前端自行取反。
        function paint(data) {
            var want = document.querySelector('[data-want-count]');
            var been = document.querySelector('[data-been-count]');
            if (want) {
                want.textContent = data.wantCnt;
            }
            if (been) {
                been.textContent = data.beenCnt;
            }
            for (var i = 0; i < buttons.length; i++) {
                var active = String(data.myVote) === buttons[i].getAttribute('data-vote');
                buttons[i].classList.toggle('is-active', active);
            }
        }

        for (var i = 0; i < buttons.length; i++) {
            buttons[i].addEventListener('click', function () {
                // 同一类型再次点击即取消，提示语与后端语义一致。
                var type = this.getAttribute('data-vote');
                var body = 'type=' + encodeURIComponent(type);
                request(ctx, '/api/spot/' + spotId + '/vote', {
                    method: 'POST',
                    headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                    body: body
                }).then(function (res) {
                    if (res.status === 401) {
                        redirectLogin(ctx);
                        return null;
                    }
                    return res.json();
                }).then(function (json) {
                    if (!json) {
                        return;
                    }
                    if (json.code === 0) {
                        paint(json.data);
                        if (hint) {
                            hint.textContent = '已记录，再点一次可以取消。';
                        }
                    } else if (json.code === 40101) {
                        redirectLogin(ctx);
                    } else if (hint) {
                        hint.textContent = json.msg || '操作失败，请稍后重试';
                    }
                }).catch(function () {
                    if (hint) {
                        hint.textContent = '网络不太稳定，请稍后重试';
                    }
                });
            });
        }
    }

    /* ===== 投稿页 ===== */
    var form = document.getElementById('spotForm');
    if (!form) {
        return;
    }
    var ctx2 = form.getAttribute('data-ctx') || '';
    var nameInput = document.getElementById('spotName');
    var imageInput = document.getElementById('spotImages');
    var hiddenUrls = document.getElementById('spotImageUrls');
    var preview = document.getElementById('spotPreview');
    var uploadStatus = document.getElementById('uploadStatus');
    var similarBox = document.getElementById('spotSimilar');
    var submitBtn = document.getElementById('spotSubmitBtn');
    var urls = [];

    if (hiddenUrls && hiddenUrls.value) {
        var existing = hiddenUrls.value.split(',');
        for (var e = 0; e < existing.length; e++) {
            if (existing[e].trim()) {
                urls.push(existing[e].trim());
            }
        }
        renderPreview();
    }

    function syncHidden() {
        if (hiddenUrls) {
            hiddenUrls.value = urls.join(',');
        }
    }

    function renderPreview() {
        if (!preview) {
            return;
        }
        preview.innerHTML = '';
        for (var i = 0; i < urls.length; i++) {
            (function (url, index) {
                var box = document.createElement('div');
                box.className = 'spot-preview-item';
                var img = document.createElement('img');
                img.src = ctx2 + url;
                img.alt = '已上传图片';
                var remove = document.createElement('button');
                remove.type = 'button';
                remove.className = 'spot-preview-remove';
                remove.setAttribute('aria-label', '删除图片');
                remove.textContent = '×';
                remove.addEventListener('click', function () {
                    urls.splice(index, 1);
                    syncHidden();
                    renderPreview();
                });
                box.appendChild(img);
                box.appendChild(remove);
                preview.appendChild(box);
            })(urls[i], i);
        }
        syncHidden();
    }

    function uploadFile(file, done) {
        window.CampusImage.compress(file, function (blob) {
            var data = new FormData();
            data.append('file', blob, 'spot.jpg');
            request(ctx2, '/api/upload', {method: 'POST', body: data})
                .then(function (res) {
                    return res.json();
                }).then(function (json) {
                    if (json && json.code === 0 && json.data && json.data.url) {
                        done(null, json.data.url);
                    } else {
                        done(new Error((json && json.msg) || '上传失败'));
                    }
                }).catch(function () {
                    done(new Error('上传失败'));
                });
        });
    }

    if (imageInput) {
        imageInput.addEventListener('change', function () {
            var files = imageInput.files;
            if (!files || files.length === 0) {
                return;
            }
            var remain = 3 - urls.length;
            if (remain <= 0) {
                uploadStatus.textContent = '最多 3 张图片';
                imageInput.value = '';
                return;
            }
            var picked = [];
            for (var i = 0; i < files.length && picked.length < remain; i++) {
                picked.push(files[i]);
            }
            if (files.length > remain && uploadStatus) {
                uploadStatus.textContent = '最多 3 张，已只保留前 ' + remain + ' 张';
            }
            var index = 0;
            function next() {
                if (index >= picked.length) {
                    imageInput.value = '';
                    if (uploadStatus) {
                        uploadStatus.textContent = '已上传 ' + urls.length + '/3 张';
                    }
                    renderPreview();
                    return;
                }
                if (uploadStatus) {
                    uploadStatus.textContent = '压缩并上传中…（' + (index + 1) + '/' + picked.length + '）';
                }
                uploadFile(picked[index], function (error, url) {
                    index++;
                    if (error) {
                        if (uploadStatus) {
                            uploadStatus.textContent = error.message;
                        }
                    } else {
                        urls.push(url);
                    }
                    next();
                });
            }
            next();
        });
    }

    /* 提交前查重：输入店名后展示已发布候选 */
    if (nameInput && similarBox) {
        var timer = null;
        nameInput.addEventListener('input', function () {
            var keyword = nameInput.value.trim();
            if (timer) {
                clearTimeout(timer);
            }
            if (keyword.length < 2) {
                similarBox.hidden = true;
                similarBox.textContent = '';
                return;
            }
            timer = setTimeout(function () {
                request(ctx2, '/api/spot/search?keyword=' + encodeURIComponent(keyword))
                    .then(function (res) {
                        return res.json();
                    }).then(function (json) {
                        if (!json || json.code !== 0 || !json.data || !json.data.length) {
                            similarBox.hidden = true;
                            similarBox.textContent = '';
                            return;
                        }
                        similarBox.hidden = false;
                        similarBox.textContent = '可能已有人投稿：';
                        for (var i = 0; i < json.data.length; i++) {
                            var item = json.data[i];
                            if (i > 0) {
                                similarBox.appendChild(document.createTextNode('、'));
                            }
                            var link = document.createElement('a');
                            link.href = ctx2 + '/spots/' + item.id;
                            link.target = '_blank';
                            link.textContent = item.name;
                            similarBox.appendChild(link);
                        }
                    }).catch(function () {
                        similarBox.hidden = true;
                    });
            }, 400);
        });
    }

    if (form && submitBtn) {
        form.addEventListener('submit', function (event) {
            // 兜底校验：正常流程已限制 3 张，防止异常状态提交超限。
            if (urls.length > 3) {
                event.preventDefault();
                uploadStatus.textContent = '最多 3 张图片';
            }
        });
    }
})();
