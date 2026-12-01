/*
 * 摇一摇交互：
 * - 点击按钮 / 手机摇动都触发；iOS 首次点击申请动作权限
 * - 前端 300ms 节流 + 1.5s 冷却，每次点击生成新的 reqId
 * - 摇出后渲染菜品卡，可确认吃过、再摇一次
 * - 今日食签与连续天数实时刷新
 */
(function () {
    'use strict';

    var page = document.getElementById('pickPage');
    if (!page) {
        return;
    }
    var ctx = page.getAttribute('data-ctx') || '';
    var MEAL_LABELS = {1: '早餐', 2: '午餐', 3: '晚餐', 4: '夜宵'};

    var shakeBtn = document.getElementById('shakeBtn');
    var hint = document.getElementById('pickHint');
    var errorBox = document.getElementById('pickError');
    var resultBox = document.getElementById('pickResult');
    var streakNum = document.getElementById('streakNum');

    var loading = false;
    var lastPickAt = 0;
    var lastMotionAt = 0;
    var motionBound = false;
    var motionAsked = false;

    shakeBtn.addEventListener('click', function () {
        requestMotion();
        doPick();
    });

    bindMotionIfPossible();

    function requestMotion() {
        if (motionAsked || motionBound) {
            return;
        }
        motionAsked = true;
        if (typeof DeviceMotionEvent !== 'undefined'
            && typeof DeviceMotionEvent.requestPermission === 'function') {
            DeviceMotionEvent.requestPermission().then(function (state) {
                if (state === 'granted') {
                    attachMotion();
                } else {
                    setHint('没有拿到动作权限，点按钮也能选。');
                }
            }).catch(function () {
                setHint('动作权限申请失败，点按钮也能选。');
            });
        } else if (typeof DeviceMotionEvent !== 'undefined') {
            attachMotion();
        }
    }

    function bindMotionIfPossible() {
        if (typeof DeviceMotionEvent !== 'undefined'
            && typeof DeviceMotionEvent.requestPermission !== 'function') {
            attachMotion();
        }
    }

    function attachMotion() {
        if (motionBound) {
            return;
        }
        motionBound = true;
        window.addEventListener('devicemotion', onMotion);
    }

    function onMotion(event) {
        var acc = event.accelerationIncludingGravity;
        if (!acc) {
            return;
        }
        // 三轴加速度绝对值之和作抖动强度，超阈值且距上次 1.5s 以上才触发。
        var power = Math.abs(acc.x || 0) + Math.abs(acc.y || 0) + Math.abs(acc.z || 0);
        var now = Date.now();
        if (power > 28 && now - lastMotionAt > 1500) {
            lastMotionAt = now;
            doPick();
        }
    }

    function doPick() {
        // loading 与 1.5s 冷却双保险，防止连点或连续摇动产生并发请求。
        if (loading) {
            return;
        }
        if (Date.now() - lastPickAt < 1500) {
            return;
        }
        loading = true;
        shakeBtn.disabled = true;
        hideError();

        var params = new URLSearchParams();
        params.append('reqId', uuid());
        params.append('mealType', document.getElementById('mealType').value);
        var canteen = document.getElementById('canteenId').value;
        if (canteen) {
            params.append('canteenId', canteen);
        }
        var maxPrice = document.getElementById('maxPrice').value;
        if (maxPrice) {
            params.append('maxPrice', maxPrice);
        }
        if (document.getElementById('noSpicy').checked) {
            params.append('noSpicy', 'true');
        }

        fetch(ctx + '/api/pick', {
            method: 'POST',
            headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
            body: params.toString(),
            credentials: 'same-origin'
        }).then(function (res) {
            return res.json();
        }).then(function (json) {
            if (json.code === 0 && json.data) {
                lastPickAt = Date.now();
                renderResult(json.data);
                refreshToday();
            } else {
                showError(json.msg || '这次没摇出来，再试一次');
            }
        }).catch(function () {
            showError('网络开小差了，再试一次');
        }).then(function () {
            loading = false;
            shakeBtn.disabled = false;
        });
    }

    function renderResult(item) {
        resultBox.hidden = false;
        resultBox.innerHTML = '';

        var card = el('article', 'pick-card result-card');
        card.appendChild(el('span', 'pick-label', '今天就吃这个'));

        var main = el('div', 'result-main');
        var cover = el('span', 'result-cover');
        if (item.imageUrl) {
            var img = document.createElement('img');
            img.src = ctx + item.imageUrl;
            img.alt = item.name || '菜品';
            cover.appendChild(img);
        } else {
            cover.appendChild(el('span', 'result-cover-char', (item.name || '?').substring(0, 1)));
        }
        main.appendChild(cover);

        var info = el('div', 'result-info');
        info.appendChild(el('h2', 'result-name', item.name || ''));
        info.appendChild(el('p', 'muted result-loc',
            (item.canteenName || '') + ' · ' + (item.floorNo == null ? '' : item.floorNo + 'F')
            + ' · ' + (item.stallName || '')));
        info.appendChild(el('p', 'result-reason', item.reason || ''));
        info.appendChild(el('p', 'result-price', '¥' + (item.price == null ? '--' : item.price)));
        main.appendChild(info);
        card.appendChild(main);

        var actions = el('div', 'result-actions');
        var eatenBtn = el('button', 'btn btn-primary btn-sm', '就吃这个');
        eatenBtn.type = 'button';
        eatenBtn.addEventListener('click', function () {
            markEaten(item.pickId, eatenBtn);
        });
        // M12：不跳详情也能把这一餐记进今日摄入
        var logBtn = el('button', 'btn btn-ghost btn-sm', '记一餐');
        logBtn.type = 'button';
        logBtn.addEventListener('click', function () {
            logMeal(item, logBtn);
        });
        var againBtn = el('button', 'btn btn-ghost btn-sm', '再摇一次');
        againBtn.type = 'button';
        againBtn.addEventListener('click', function () {
            lastPickAt = 0;
            doPick();
        });
        actions.appendChild(eatenBtn);
        actions.appendChild(logBtn);
        actions.appendChild(againBtn);
        card.appendChild(actions);

        resultBox.appendChild(card);
    }

    function markEaten(pickId, button) {
        button.disabled = true;
        fetch(ctx + '/api/pick/' + pickId + '/eaten', {
            method: 'POST',
            credentials: 'same-origin'
        }).then(function (res) {
            return res.json();
        }).then(function (json) {
            if (json.code === 0) {
                button.textContent = '已记录，好好吃饭';
                refreshToday();
            } else {
                showError(json.msg || '记录失败');
                button.disabled = false;
            }
        }).catch(function () {
            showError('网络开小差了');
            button.disabled = false;
        });
    }

    // 按当前时间推断餐次：<10 早餐、<15 午餐、<21 晚餐，其余加餐
    function currentMealType() {
        var hour = new Date().getHours();
        if (hour < 10) {
            return 1;
        }
        if (hour < 15) {
            return 2;
        }
        if (hour < 21) {
            return 3;
        }
        return 4;
    }

    function newClientId() {
        if (window.crypto && typeof window.crypto.randomUUID === 'function') {
            return window.crypto.randomUUID();
        }
        return 'm' + Date.now() + Math.random().toString(16).slice(2, 10);
    }

    // 记一餐：菜品没营养数据时后端会拒绝，这里直接展示提示
    function logMeal(item, button) {
        if (!item.dishId) {
            showError('这道菜暂时不能记餐');
            return;
        }
        button.disabled = true;
        var mealType = item.mealType >= 1 && item.mealType <= 4 ? item.mealType : currentMealType();
        fetch(ctx + '/api/nutrition/log', {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            credentials: 'same-origin',
            body: JSON.stringify({
                dishId: item.dishId,
                mealType: mealType,
                servings: 1,
                clientId: newClientId()
            })
        }).then(function (res) {
            return res.json();
        }).then(function (json) {
            if (json.code === 0) {
                button.textContent = '已记一餐';
            } else {
                showError(json.msg || '记餐失败');
                button.disabled = false;
            }
        }).catch(function () {
            showError('网络开小差了');
            button.disabled = false;
        });
    }

    function refreshToday() {
        fetch(ctx + '/api/pick/today', {credentials: 'same-origin'})
            .then(function (res) {
                return res.json();
            })
            .then(function (json) {
                if (json.code === 0 && json.data) {
                    renderToday(json.data);
                    if (streakNum) {
                        streakNum.textContent = json.data.streak;
                    }
                }
            }).catch(function () {
                /* today 刷新失败不影响本次摇一摇结果 */
            });
    }

    function renderToday(data) {
        var grid = document.getElementById('todayGrid');
        if (!grid) {
            return;
        }
        grid.innerHTML = '';
        var items = data.items || [];
        // 固定渲染早/午/晚/夜宵四个槽位，无记录显示“待揭晓”。
        [1, 2, 3, 4].forEach(function (meal) {
            var slot = el('div', 'today-slot');
            slot.appendChild(el('span', 'slot-label', MEAL_LABELS[meal]));
            var body = el('div', 'slot-body');
            var found = false;
            items.forEach(function (item) {
                if (item.mealType !== meal) {
                    return;
                }
                found = true;
                var link = el('a', 'slot-dish');
                link.href = ctx + '/dish/' + item.dishId;
                link.appendChild(el('span', 'slot-name', item.name || ''));
                var meta = item.createTime || '';
                if (item.eaten === 1) {
                    meta += ' · 已吃';
                }
                link.appendChild(el('span', 'slot-meta', meta));
                body.appendChild(link);
            });
            if (!found) {
                body.appendChild(el('span', 'slot-empty', '待揭晓'));
            }
            slot.appendChild(body);
            grid.appendChild(slot);
        });
    }

    function el(tag, className, text) {
        var node = document.createElement(tag);
        if (className) {
            node.className = className;
        }
        if (text !== undefined) {
            node.textContent = text;
        }
        return node;
    }

    function setHint(text) {
        if (hint) {
            hint.textContent = text;
        }
    }

    function showError(text) {
        if (!errorBox) {
            return;
        }
        errorBox.textContent = text;
        errorBox.hidden = false;
    }

    function hideError() {
        if (errorBox) {
            errorBox.hidden = true;
            errorBox.textContent = '';
        }
    }

    function uuid() {
        // reqId 供后端幂等（uk_req），重复请求不会重复计数。
        if (window.crypto && typeof window.crypto.randomUUID === 'function') {
            return window.crypto.randomUUID();
        }
        return 'p-' + Date.now() + '-' + Math.random().toString(16).slice(2);
    }
})();
