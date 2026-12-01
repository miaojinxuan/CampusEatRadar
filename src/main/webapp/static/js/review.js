/*
 * 评价页交互：标签合并、图片上传、有用投票。
 * CSP 只允许外置脚本，所以不写内联 JS。
 */
(function () {
    'use strict';

    var form = document.getElementById('reviewForm');
    if (form) {
        var ctx = form.getAttribute('data-ctx') || '';
        bindTags(form);
        bindUpload(ctx);
    }
    bindUseful();
})();

function bindTags(form) {
    form.addEventListener('submit', function () {
        var field = document.getElementById('tags');
        if (!field) {
            return;
        }
        var values = [];
        var checks = document.querySelectorAll('.tag-check:checked');
        for (var i = 0; i < checks.length; i++) {
            values.push(checks[i].value);
        }
        field.value = values.join(',');
    });
}

function bindUpload(ctx) {
    var input = document.getElementById('imageFile');
    var hidden = document.getElementById('imageUrls');
    var preview = document.getElementById('imagePreviewList');
    var status = document.getElementById('uploadStatus');
    var uploadBtn = document.getElementById('imageUploadBtn');
    var uploadTitle = document.getElementById('imageUploadTitle');
    if (!input || !hidden || !preview) {
        return;
    }

    input.addEventListener('change', function () {
        var files = Array.prototype.slice.call(input.files || []).slice(0, 3);
        if (files.length === 0) {
            return;
        }
        var urls = hidden.value ? hidden.value.split(',').filter(Boolean) : [];
        if (status) {
            status.textContent = '上传中…';
        }
        input.disabled = true;
        if (uploadBtn) {
            uploadBtn.classList.add('is-uploading');
        }
        if (uploadTitle) {
            uploadTitle.textContent = '上传中…';
        }

        var chain = Promise.resolve();
        files.forEach(function (file) {
            chain = chain.then(function () {
                var data = new FormData();
                data.append('file', file);
                return fetch(ctx + '/api/upload', {
                    method: 'POST',
                    body: data,
                    credentials: 'same-origin'
                }).then(function (res) {
                    return res.json();
                }).then(function (json) {
                    if (json.code === 0 && json.data && json.data.url) {
                        urls.push(json.data.url);
                    } else if (status) {
                        status.textContent = json.msg || '上传失败';
                    }
                });
            });
        });

        chain.then(function () {
            var finalUrls = urls.slice(0, 3);
            hidden.value = finalUrls.join(',');
            renderPreview(ctx, preview, finalUrls);
            if (status) {
                status.textContent = finalUrls.length
                    ? '已选择 ' + finalUrls.length + ' 张，提交后一起送审'
                    : '';
            }
            finishUpload(input, uploadBtn, uploadTitle, finalUrls.length > 0);
        }).catch(function () {
            if (status) {
                status.textContent = '上传失败，请重试';
            }
            finishUpload(input, uploadBtn, uploadTitle,
                hidden.value.split(',').filter(Boolean).length > 0);
        });
    });
}

function finishUpload(input, uploadBtn, uploadTitle, hasFiles) {
    input.disabled = false;
    if (uploadBtn) {
        uploadBtn.classList.remove('is-uploading');
        if (hasFiles) {
            uploadBtn.classList.add('has-files');
        } else {
            uploadBtn.classList.remove('has-files');
        }
    }
    if (uploadTitle) {
        uploadTitle.textContent = hasFiles ? '继续添加图片' : '选择图片';
    }
}

function renderPreview(ctx, preview, urls) {
    preview.innerHTML = '';
    urls.forEach(function (url) {
        var img = document.createElement('img');
        img.src = ctx + url;
        img.alt = '评价图片';
        preview.appendChild(img);
    });
}

function bindUseful() {
    var buttons = document.querySelectorAll('.useful-btn');
    for (var i = 0; i < buttons.length; i++) {
        buttons[i].addEventListener('click', function () {
            var btn = this;
            var id = btn.getAttribute('data-id');
            var ctx = btn.getAttribute('data-ctx') || '';
            btn.disabled = true;
            fetch(ctx + '/api/review/' + id + '/useful', {
                method: 'POST',
                credentials: 'same-origin'
            }).then(function (res) {
                return res.json();
            }).then(function (json) {
                if (json.code === 0) {
                    var span = btn.querySelector('.useful-count');
                    if (span) {
                        span.textContent = json.data;
                    }
                } else {
                    alert(json.msg || '操作失败');
                }
                btn.disabled = false;
            }).catch(function () {
                alert('网络异常，请稍后再试');
                btn.disabled = false;
            });
        });
    }
}
