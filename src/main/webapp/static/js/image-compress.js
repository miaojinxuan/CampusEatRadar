/*
 * 前端图片压缩：最长边 1280，JPEG 0.85。
 * 压缩失败或压缩后更大时回退原文件，后端 UploadService 仍会兜底。
 * 仅处理 image/*，其他类型原样回调；依赖 canvas 与 URL.createObjectURL。
 */
(function () {
    'use strict';

    var MAX_EDGE = 1280;
    var QUALITY = 0.85;

    function compress(file, done) {
        if (!window.URL || !window.HTMLCanvasElement || !file.type
                || file.type.indexOf('image/') !== 0) {
            done(file);
            return;
        }
        var objectUrl = URL.createObjectURL(file);
        var image = new Image();
        image.onload = function () {
            var width = image.naturalWidth;
            var height = image.naturalHeight;
            var scale = Math.min(1, MAX_EDGE / Math.max(width, height)); // 等比缩放，不放大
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
            // 透明 PNG 转 JPEG 时铺白底，避免透明区域变黑。
            g.fillStyle = '#ffffff';
            g.fillRect(0, 0, targetWidth, targetHeight);
            g.drawImage(image, 0, 0, targetWidth, targetHeight);
            URL.revokeObjectURL(objectUrl);
            if (!canvas.toBlob) {
                done(file);
                return;
            }
            canvas.toBlob(function (blob) {
                // 压缩后为空或反而更大时退回原文件。
                done(blob && blob.size > 0 && blob.size < file.size ? blob : file);
            }, 'image/jpeg', QUALITY);
        };
        image.onerror = function () {
            URL.revokeObjectURL(objectUrl);
            done(file);
        };
        image.src = objectUrl;
    }

    window.CampusImage = {compress: compress};
})();
