(function () {
    var img = document.querySelector('[data-captcha-img]');
    if (!img) {
        return;
    }
    img.addEventListener('click', function () {
        var base = img.getAttribute('data-src');
        img.src = base + '?t=' + Date.now();
    });
})();
