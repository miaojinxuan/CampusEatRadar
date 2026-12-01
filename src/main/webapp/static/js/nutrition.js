/*
 * M12 饮食营养前端：
 * - 详情页：记一餐
 * - 今日页：常吃快捷添加、删除记录
 * - 周趋势：ECharts 7 天热量图
 * 脚本外置，符合 CSP；所有请求带 same-origin Cookie。
 */
(function () {
    'use strict';

    var page = document.querySelector('.nutrition-page');
    if (!page) {
        return;
    }
    var ctx = page.getAttribute('data-ctx') || '';

    function newClientId() {
        if (window.crypto && typeof window.crypto.randomUUID === 'function') {
            return window.crypto.randomUUID();
        }
        return 'm' + Date.now() + Math.random().toString(16).slice(2, 10);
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

    function postJson(url, payload) {
        return fetch(ctx + url, {
            method: 'POST',
            headers: {'Content-Type': 'application/json'},
            credentials: 'same-origin',
            body: JSON.stringify(payload)
        }).then(function (res) {
            return res.json();
        });
    }

    function showAlert(message) {
        var box = document.getElementById('nutritionAlert');
        if (box) {
            box.textContent = message;
            box.hidden = false;
            box.scrollIntoView({behavior: 'smooth', block: 'nearest'});
        }
    }

    // ===== 详情页记一餐 =====
    var logForm = document.getElementById('nutritionLogForm');
    if (logForm) {
        logForm.addEventListener('submit', function (event) {
            event.preventDefault();
            var button = document.getElementById('nutritionLogBtn');
            var msg = document.getElementById('nutritionLogMsg');
            var dishId = Number(logForm.getAttribute('data-dish-id'));
            var mealType = Number(document.getElementById('nutriMealType').value);
            var servings = Number(document.getElementById('nutriServings').value);
            button.disabled = true;
            postJson('/api/nutrition/log', {
                dishId: dishId,
                mealType: mealType,
                servings: servings,
                clientId: newClientId()
            }).then(function (json) {
                button.disabled = false;
                if (json.code === 0) {
                    button.textContent = '再记一餐';
                    msg.textContent = '已记入今日摄入，可在「营养 → 今日」查看汇总。';
                } else {
                    msg.textContent = json.msg || '记餐失败，请稍后再试';
                }
            }).catch(function () {
                button.disabled = false;
                msg.textContent = '网络开小差了，请稍后再试';
            });
        });
    }

    // ===== 今日页：常吃快捷添加 =====
    var quickButtons = page.querySelectorAll('[data-quick-add]');
    Array.prototype.forEach.call(quickButtons, function (button) {
        button.addEventListener('click', function () {
            button.disabled = true;
            postJson('/api/nutrition/log', {
                dishId: Number(button.getAttribute('data-quick-add')),
                mealType: currentMealType(),
                servings: Number(button.getAttribute('data-servings') || '1'),
                clientId: newClientId()
            }).then(function (json) {
                if (json.code === 0) {
                    window.location.reload();
                } else {
                    button.disabled = false;
                    showAlert(json.msg || '记餐失败');
                }
            }).catch(function () {
                button.disabled = false;
                showAlert('网络开小差了，请稍后再试');
            });
        });
    });

    // ===== 今日页：删除记录 =====
    var deleteButtons = page.querySelectorAll('[data-log-delete]');
    Array.prototype.forEach.call(deleteButtons, function (button) {
        button.addEventListener('click', function () {
            if (!window.confirm('删除这条记餐记录？')) {
                return;
            }
            button.disabled = true;
            postJson('/api/nutrition/log/' + button.getAttribute('data-log-delete') + '/delete', {})
                .then(function (json) {
                    if (json.code === 0) {
                        window.location.reload();
                    } else {
                        button.disabled = false;
                        showAlert(json.msg || '删除失败');
                    }
                }).catch(function () {
                    button.disabled = false;
                    showAlert('网络开小差了，请稍后再试');
                });
        });
    });

    // ===== 周趋势 =====
    var chartEl = document.getElementById('weekChart');
    if (!chartEl) {
        return;
    }
    var hint = document.getElementById('weekHint');
    if (!window.echarts) {
        if (hint) {
            hint.textContent = '图表库加载失败，请刷新页面重试。';
        }
        return;
    }

    var chart = window.echarts.init(chartEl);
    chart.showLoading();
    fetch(ctx + '/api/nutrition/week', {credentials: 'same-origin'})
        .then(function (res) {
            return res.json();
        })
        .then(function (json) {
            chart.hideLoading();
            if (json.code !== 0 || !json.data) {
                if (hint) {
                    hint.textContent = json.msg || '趋势加载失败';
                }
                return;
            }
            renderWeek(json.data);
        }).catch(function () {
            chart.hideLoading();
            if (hint) {
                hint.textContent = '网络开小差了，趋势加载失败';
            }
        });

    function renderWeek(data) {
        var days = data.days || [];
        var labels = [];
        var calories = [];
        days.forEach(function (day) {
            labels.push(day.label || '');
            calories.push(day.calories || 0);
        });

        document.getElementById('avgCalories').textContent = (data.averageCalories || 0) + ' 千卡';
        document.getElementById('avgProtein').textContent = (data.averageProtein || 0) + ' g';
        document.getElementById('weekTarget').textContent =
            data.targetCalories > 0 ? data.targetCalories + ' 千卡' : '未设置';

        var series = {
            name: '热量',
            type: 'bar',
            data: calories,
            barMaxWidth: 40,
            itemStyle: {color: '#e85d2a', borderRadius: [8, 8, 0, 0]}
        };
        if (data.targetCalories > 0) {
            series.markLine = {
                symbol: 'none',
                lineStyle: {color: '#4f7a68', type: 'dashed'},
                label: {formatter: '目标 {c}', color: '#4f7a68'},
                data: [{yAxis: data.targetCalories}]
            };
        }

        chart.setOption({
            color: ['#e85d2a'],
            grid: {left: 12, right: 20, top: 36, bottom: 10, containLabel: true},
            tooltip: {
                trigger: 'axis',
                valueFormatter: function (value) {
                    return value + ' 千卡';
                }
            },
            xAxis: {
                type: 'category',
                data: labels,
                axisLine: {lineStyle: {color: '#e8dfd4'}},
                axisLabel: {color: '#7a7068'}
            },
            yAxis: {
                type: 'value',
                name: '千卡',
                splitLine: {lineStyle: {color: '#f0e9df'}},
                axisLabel: {color: '#7a7068'}
            },
            series: [series]
        });
        if (hint) {
            hint.textContent = data.startDate + ' ~ ' + data.endDate
                + '，没有记餐的日期按 0 显示。';
        }
    }

    window.addEventListener('resize', function () {
        chart.resize();
    });
})();
