/**
 * 全局加载体验：顶部进度条、按钮 loading、防重复提交、上传进度、慢请求提示。
 * 零依赖，仅使用浏览器原生 API；通过 loading.js 自动注入 loading.css。
 */
(function () {
    'use strict';

    /* ---------- 样式自动注入 ---------- */
    var me = document.currentScript || document.querySelector('script[src*="loading.js"]');
    var src = me ? me.src : '';
    var cssHref = src
        ? src.replace(/\/static\/js\/loading\.js.*$/, '/static/css/loading.css')
        : '/static/css/loading.css';
    if (!document.querySelector('link[data-app-loading]')) {
        var link = document.createElement('link');
        link.rel = 'stylesheet';
        link.href = cssHref;
        link.setAttribute('data-app-loading', '1');
        (document.head || document.documentElement).appendChild(link);
    }

    /* ---------- 顶部进度条与慢请求提示 ---------- */
    var wrap = null;
    var fill = null;
    var hint = null;
    var visible = false;
    var width = 0;
    var showTimer = 0;
    var slowTimer = 0;
    var growTimer = 0;
    var hideTimer = 0;
    var navTimer = 0;
    var leaving = false;

    function ensureEls() {
        if (wrap || !document.body) {
            return;
        }
        wrap = document.createElement('div');
        wrap.className = 'app-progress';
        wrap.setAttribute('aria-hidden', 'true');
        fill = document.createElement('div');
        fill.className = 'app-progress-bar';
        wrap.appendChild(fill);
        document.body.appendChild(wrap);

        hint = document.createElement('div');
        hint.className = 'app-slow-hint';
        hint.setAttribute('role', 'status');
        hint.setAttribute('aria-live', 'polite');
        document.body.appendChild(hint);
    }

    function render() {
        if (fill) {
            fill.style.transform = 'scaleX(' + Math.min(width, 100) / 100 + ')';
        }
    }

    function show() {
        ensureEls();
        if (!wrap) {
            return;
        }
        clearTimeout(hideTimer);
        visible = true;
        width = Math.max(width, 8);
        render();
        wrap.classList.add('is-visible');
        wrap.classList.remove('is-done');
        clearInterval(growTimer);
        growTimer = setInterval(function () {
            if (!visible) {
                return;
            }
            // 缓慢逼近 80%，完成时再补到 100%
            width += (80 - width) * 0.06;
            if (width > 78) {
                width = 78;
            }
            render();
        }, 320);

        clearTimeout(slowTimer);
        slowTimer = setTimeout(function () {
            if (!visible) {
                return;
            }
            showHint('仍在处理，请稍候…');
            setTimeout(function () {
                if (visible) {
                    showHint('网络较慢，可稍后重试');
                }
            }, 22000);
        }, 8000);
    }

    function showHint(text) {
        if (!hint) {
            return;
        }
        hint.textContent = text;
        hint.classList.add('is-visible');
    }

    function hideHint() {
        if (hint) {
            hint.classList.remove('is-visible');
        }
    }

    function begin(delay) {
        ensureEls();
        if (visible) {
            return;
        }
        clearTimeout(showTimer);
        showTimer = setTimeout(show, typeof delay === 'number' ? delay : 0);
    }

    function done() {
        clearTimeout(showTimer);
        clearTimeout(slowTimer);
        clearInterval(growTimer);
        clearTimeout(hideTimer);
        hideHint();
        if (!visible) {
            width = 0;
            return;
        }
        width = 100;
        render();
        if (wrap) {
            wrap.classList.add('is-done');
        }
        hideTimer = setTimeout(function () {
            visible = false;
            width = 0;
            render();
            if (wrap) {
                wrap.classList.remove('is-visible', 'is-done');
            }
        }, 220);
    }

    /* ---------- 按钮 loading 与防重复提交 ---------- */
    var original = typeof WeakMap === 'function' ? new WeakMap() : null;

    function loadingText(btn) {
        return btn.getAttribute('data-loading-text') || '处理中…';
    }

    function lockButton(btn) {
        if (!btn || btn.getAttribute('data-loading') === 'off') {
            return;
        }
        if (!original) {
            return;
        }
        if (original.has(btn)) {
            return;
        }
        if (btn.tagName === 'INPUT') {
            original.set(btn, {type: 'value', text: btn.value});
            btn.value = loadingText(btn);
        } else {
            original.set(btn, {type: 'html', html: btn.innerHTML});
            var minWidth = btn.offsetWidth;
            if (minWidth > 0) {
                btn.style.minWidth = minWidth + 'px';
            }
            btn.textContent = '';
            var spinner = document.createElement('span');
            spinner.className = 'app-btn-spinner';
            btn.appendChild(spinner);
            btn.appendChild(document.createTextNode(loadingText(btn)));
        }
        btn.classList.add('is-loading');
        btn.setAttribute('aria-disabled', 'true');
    }

    function unlockButton(btn) {
        if (!btn || !original || !original.has(btn)) {
            return;
        }
        var saved = original.get(btn);
        if (saved.type === 'value') {
            btn.value = saved.text;
        } else {
            btn.innerHTML = saved.html;
        }
        btn.classList.remove('is-loading');
        btn.removeAttribute('aria-disabled');
        btn.style.minWidth = '';
        original.delete(btn);
    }

    function formButtons(form) {
        return form.querySelectorAll('button[type="submit"],button:not([type]),input[type="submit"]');
    }

    function lockForm(form) {
        if (form.getAttribute('data-submitting') === '1') {
            return false;
        }
        form.setAttribute('data-submitting', '1');
        form.setAttribute('aria-busy', 'true');
        var buttons = formButtons(form);
        for (var i = 0; i < buttons.length; i++) {
            lockButton(buttons[i]);
        }
        return true;
    }

    function unlockAll() {
        var forms = document.querySelectorAll('form[data-submitting="1"]');
        for (var i = 0; i < forms.length; i++) {
            var form = forms[i];
            form.removeAttribute('data-submitting');
            form.removeAttribute('aria-busy');
            var buttons = formButtons(form);
            for (var j = 0; j < buttons.length; j++) {
                unlockButton(buttons[j]);
            }
        }
    }

    document.addEventListener('submit', function (event) {
        var form = event.target;
        if (!form || form.tagName !== 'FORM') {
            return;
        }
        begin(0);
        if (event.defaultPrevented) {
            done();
            return;
        }
        var method = (form.getAttribute('method') || 'get').toLowerCase();
        if (method === 'get' || form.hasAttribute('data-no-loading')) {
            return;
        }
        if (!lockForm(form)) {
            event.preventDefault();
            return;
        }
        // 页面脚本可能在本次事件中取消提交，下一轮事件循环再判断并恢复
        setTimeout(function () {
            if (event.defaultPrevented) {
                unlockAll();
            }
        }, 0);
    }, false);

    /* ---------- 整页导航进度 ---------- */
    document.addEventListener('click', function (event) {
        var target = event.target;
        var anchor = target && target.closest ? target.closest('a[href]') : null;
        if (!anchor) {
            return;
        }
        if (event.defaultPrevented || event.button !== 0
            || event.metaKey || event.ctrlKey || event.shiftKey || event.altKey) {
            return;
        }
        if (anchor.target === '_blank' || anchor.hasAttribute('download')
            || anchor.hasAttribute('data-no-loading')) {
            return;
        }
        var href = anchor.getAttribute('href');
        if (!href || href.charAt(0) === '#' || /^(javascript|mailto|tel):/i.test(href)) {
            return;
        }
        var url;
        try {
            url = new URL(anchor.href, location.href);
        } catch (e) {
            return;
        }
        if (url.origin !== location.origin) {
            return;
        }
        if (url.pathname === location.pathname && url.search === location.search && url.hash) {
            return;
        }
        begin(80);
        // 某些链接被页面脚本拦截，1.5 秒内没有真正离开则收回进度条
        clearTimeout(navTimer);
        navTimer = setTimeout(function () {
            if (!leaving) {
                done();
            }
        }, 1500);
    }, false);

    window.addEventListener('beforeunload', function () {
        leaving = true;
    });

    window.addEventListener('pageshow', function () {
        leaving = false;
        clearTimeout(navTimer);
        unlockAll();
        done();
    });

    /* ---------- 上传进度（包装 fetch，覆盖现有上传调用） ---------- */
    function hasFile(formData) {
        var found = false;
        if (formData && typeof formData.forEach === 'function') {
            formData.forEach(function (value) {
                if (typeof File !== 'undefined' && value instanceof File) {
                    found = true;
                }
            });
        }
        return found;
    }

    function firstFileName(formData) {
        var name = '图片';
        if (formData && typeof formData.forEach === 'function') {
            formData.forEach(function (value) {
                if (name === '图片' && typeof File !== 'undefined' && value instanceof File) {
                    name = value.name || name;
                }
            });
        }
        return name;
    }

    function formatSize(bytes) {
        if (!bytes) {
            return '0 KB';
        }
        if (bytes >= 1024 * 1024) {
            return (bytes / 1024 / 1024).toFixed(1) + ' MB';
        }
        return Math.max(1, Math.round(bytes / 1024)) + ' KB';
    }

    var panel = null;
    var panelFill = null;
    var panelName = null;
    var panelMeta = null;
    var panelTimer = 0;

    function ensurePanel() {
        if (panel || !document.body) {
            return;
        }
        panel = document.createElement('div');
        panel.className = 'app-upload';
        panel.setAttribute('role', 'status');
        panel.setAttribute('aria-live', 'polite');

        var head = document.createElement('div');
        head.className = 'app-upload-head';
        panelName = document.createElement('span');
        panelName.className = 'app-upload-name';
        var cancel = document.createElement('button');
        cancel.type = 'button';
        cancel.className = 'app-upload-cancel';
        cancel.textContent = '取消';
        cancel.addEventListener('click', function () {
            if (panel._xhr) {
                panel._aborted = true;
                panel._xhr.abort();
            }
        });
        head.appendChild(panelName);
        head.appendChild(cancel);

        var track = document.createElement('div');
        track.className = 'app-upload-track';
        panelFill = document.createElement('div');
        panelFill.className = 'app-upload-fill';
        track.appendChild(panelFill);

        panelMeta = document.createElement('div');
        panelMeta.className = 'app-upload-meta';

        panel.appendChild(head);
        panel.appendChild(track);
        panel.appendChild(panelMeta);
        document.body.appendChild(panel);
    }

    function showPanel(name) {
        ensurePanel();
        clearTimeout(panelTimer);
        if (!panel) {
            return;
        }
        panelName.textContent = name;
        panelFill.style.width = '0%';
        panelMeta.textContent = '准备上传…';
        panel.style.display = '';
    }

    function updatePanel(loaded, total) {
        if (!panel || !panelFill) {
            return;
        }
        if (total > 0) {
            var percent = Math.min(100, Math.round(loaded / total * 100));
            panelFill.style.width = percent + '%';
            panelMeta.textContent = percent + '% · ' + formatSize(loaded) + ' / ' + formatSize(total);
        } else {
            panelMeta.textContent = '上传中… ' + formatSize(loaded);
        }
    }

    function hidePanel() {
        if (!panel) {
            return;
        }
        panel._xhr = null;
        panelTimer = setTimeout(function () {
            if (panel && !panel._xhr) {
                panel.style.display = 'none';
            }
        }, 500);
    }

    function uploadWithProgress(input, init) {
        return new Promise(function (resolve, reject) {
            var url = typeof input === 'string' ? input : (input && input.url) || String(input);
            var method = init.method || (input && input.method) || 'POST';
            var xhr = new XMLHttpRequest();
            panel = panel || null;
            showPanel(firstFileName(init.body));
            panel._xhr = xhr;
            panel._aborted = false;
            begin(0);

            xhr.open(method, url, true);
            if (typeof init.credentials === 'undefined' || init.credentials !== 'omit') {
                xhr.withCredentials = true;
            }
            if (init.headers) {
                try {
                    new Headers(init.headers).forEach(function (value, key) {
                        xhr.setRequestHeader(key, value);
                    });
                } catch (e) {
                    // 忽略无法解析的 header
                }
            }

            xhr.upload.onprogress = function (event) {
                if (event.lengthComputable) {
                    updatePanel(event.loaded, event.total);
                } else {
                    updatePanel(event.loaded, 0);
                }
            };

            xhr.onload = function () {
                hidePanel();
                done();
                var bodyText = xhr.responseText || '';
                if (typeof Response === 'function') {
                    var headers = new Headers();
                    (xhr.getAllResponseHeaders() || '').trim().split(/[\r\n]+/).forEach(function (line) {
                        var index = line.indexOf(':');
                        if (index > 0) {
                            headers.append(line.slice(0, index).trim(), line.slice(index + 1).trim());
                        }
                    });
                    resolve(new Response(bodyText, {
                        status: xhr.status || 200,
                        statusText: xhr.statusText || '',
                        headers: headers
                    }));
                } else {
                    resolve({
                        ok: xhr.status >= 200 && xhr.status < 300,
                        status: xhr.status,
                        text: function () { return Promise.resolve(bodyText); },
                        json: function () {
                            return Promise.resolve(bodyText ? JSON.parse(bodyText) : {});
                        }
                    });
                }
            };

            xhr.onerror = function () {
                hidePanel();
                done();
                reject(new Error('网络异常，上传失败'));
            };

            xhr.onabort = function () {
                hidePanel();
                done();
                var error = new Error('已取消上传');
                error.aborted = true;
                reject(error);
            };

            xhr.send(init.body);
        });
    }

    var nativeFetch = window.fetch;
    if (typeof nativeFetch === 'function') {
        window.fetch = function (input, init) {
            init = init || {};
            if (typeof FormData !== 'undefined' && init.body instanceof FormData && hasFile(init.body)) {
                return uploadWithProgress(input, init);
            }
            begin(150);
            return nativeFetch.call(window, input, init).then(function (response) {
                done();
                return response;
            }, function (error) {
                done();
                throw error;
            });
        };
    }

    // 暴露少量能力，便于后续骨架屏和局部刷新复用
    window.AppLoading = {
        begin: begin,
        done: done,
        skeleton: function (container) {
            if (container) {
                container.setAttribute('aria-busy', 'true');
            }
        },
        skeletonDone: function (container) {
            if (container) {
                container.removeAttribute('aria-busy');
            }
        }
    };
})();
