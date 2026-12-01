(function () {
    var form = document.getElementById('dishForm');
    if (!form) {
        return;
    }
    var ctx = form.getAttribute('data-ctx') || '';
    var fileInput = document.getElementById('imageFile');
    var urlInput = document.getElementById('imageUrl');
    var preview = document.getElementById('imagePreview');
    var statusText = document.getElementById('uploadStatus');
    if (!fileInput || !urlInput || !preview) {
        return;
    }

    var MAX_EDGE = 1280;
    var QUALITY = 0.85;

    /**
     * 前端先压缩：最长边缩到 1280 内并转 JPEG。
     * 压缩失败或反而更大时回退原文件，交给后端兜底。
     */
    function compress(file, done) {
        if (!window.URL || !window.HTMLCanvasElement || !file.type || file.type.indexOf('image/') !== 0) {
            done(file);
            return;
        }
        var objectUrl = URL.createObjectURL(file);
        var image = new Image();
        image.onload = function () {
            var width = image.naturalWidth;
            var height = image.naturalHeight;
            var scale = Math.min(1, MAX_EDGE / Math.max(width, height));
            var targetWidth = Math.max(1, Math.round(width * scale));
            var targetHeight = Math.max(1, Math.round(height * scale));
            var canvas = document.createElement('canvas');
            canvas.width = targetWidth;
            canvas.height = targetHeight;
            var g = canvas.getContext('2d');
            if (!g) {
                URL.revokeObjectURL(objectUrl);
                done(file);
                return;
            }
            g.fillStyle = '#ffffff';
            g.fillRect(0, 0, targetWidth, targetHeight);
            g.drawImage(image, 0, 0, targetWidth, targetHeight);
            URL.revokeObjectURL(objectUrl);
            if (!canvas.toBlob) {
                done(file);
                return;
            }
            canvas.toBlob(function (blob) {
                done(blob && blob.size > 0 && blob.size < file.size ? blob : file);
            }, 'image/jpeg', QUALITY);
        };
        image.onerror = function () {
            URL.revokeObjectURL(objectUrl);
            done(file);
        };
        image.src = objectUrl;
    }

    fileInput.addEventListener('change', function () {
        if (!fileInput.files || fileInput.files.length === 0) {
            return;
        }
        var original = fileInput.files[0];
        statusText.textContent = '压缩中…';
        compress(original, function (blob) {
            var data = new FormData();
            data.append('file', blob, 'upload.jpg');
            statusText.textContent = '上传中…';
            fetch(ctx + '/api/upload', {
                method: 'POST',
                body: data,
                credentials: 'same-origin'
            }).then(function (response) {
                return response.json();
            }).then(function (json) {
                if (!json || json.code !== 0) {
                    throw new Error((json && json.msg) || '上传失败');
                }
                urlInput.value = json.data.url;
                preview.src = ctx + json.data.url;
                preview.classList.remove('hidden');
                statusText.textContent = '已上传，保存后生效';
            }).catch(function (error) {
                statusText.textContent = error.message || '上传失败';
            });
        });
    });
})();
