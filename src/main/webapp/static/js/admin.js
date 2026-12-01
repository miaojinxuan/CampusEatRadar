/*
 * 后台统计图表：食堂均分、评价趋势、热度 Top N、评分分布。
 * 页面约定：容器 #dashboardCharts[data-ctx] + 4 个图表 div，
 * 评分分布可选 #scoreDistDish（菜品下拉）与 data-dish-id 初始值。
 * CSP 只允许外置脚本。
 */
(function () {
    'use strict';

    var root = document.getElementById('dashboardCharts');
    if (!root || !window.echarts) {
        return;
    }

    var ctx = root.getAttribute('data-ctx') || '';
    var charts = [];

    var CALIBER_CANTEEN = '口径：在售菜品有效评价加权均分 = SUM(score_sum) / SUM(score_cnt)';
    var CALIBER_TREND = '口径：审核通过且未删除的评价，按自然日聚合，近 14 天';
    var CALIBER_PICK = '口径：近 7 天被摇中次数，排除“不喜欢”，仅展示前 10';
    var CALIBER_DIST = '口径：审核通过且未删除的评价，按总评星级分组';

    init();

    function init() {
        loadCanteenAvg();
        loadTrend();
        loadPickTop();
        bindExport();

        var select = document.getElementById('scoreDistDish');
        var dishId = root.getAttribute('data-dish-id')
            || (select && select.value);
        if (dishId) {
            loadScoreDist(dishId);
        }
        if (select) {
            select.addEventListener('change', function () {
                loadScoreDist(select.value);
            });
        }

        var timer = null;
        // resize 做 150ms 防抖，避免拖拽窗口时高频重绘。
        window.addEventListener('resize', function () {
            clearTimeout(timer);
            timer = setTimeout(function () {
                charts.forEach(function (chart) {
                    chart.resize();
                });
            }, 150);
        });
    }

    function getJson(url) {
        return fetch(ctx + url, {credentials: 'same-origin'}).then(function (res) {
            return res.json();
        });
    }

    /* 全量导出属于高危操作：先二次认证，再跳转下载。 */
    function bindExport() {
        var btn = document.getElementById('exportAllBtn');
        if (!btn) {
            return;
        }
        btn.addEventListener('click', function () {
            var password = window.prompt('导出全量数据需要二次认证，请输入当前账号密码：');
            if (!password) {
                return;
            }
            fetch(ctx + '/api/auth/reauth', {
                method: 'POST',
                credentials: 'same-origin',
                headers: {'Content-Type': 'application/x-www-form-urlencoded;charset=UTF-8'},
                body: 'password=' + encodeURIComponent(password)
            }).then(function (res) {
                return res.json();
            }).then(function (json) {
                // 二次认证通过才跳转下载，避免误点直接导出全量数据。
                if (json.code === 0) {
                    window.location.href = ctx + btn.getAttribute('data-export-url');
                } else {
                    alert(json.msg || '二次认证失败');
                }
            }).catch(function () {
                alert('网络异常，请稍后再试');
            });
        });
    }

    function mount(id) {
        var el = document.getElementById(id);
        if (!el) {
            return null;
        }
        var chart = window.echarts.init(el);
        charts.push(chart);
        return chart;
    }

    function emptyOption(title, caliber) {
        // 无数据时统一展示口径说明 + 占位文案，避免空白图表。
        return {
            title: {text: title, subtext: caliber + '\n暂无数据'},
            graphic: [{
                type: 'text',
                left: 'center',
                top: 'middle',
                style: {text: '暂无数据', fill: '#999', fontSize: 14}
            }]
        };
    }

    function baseTitle(title, caliber) {
        return {
            text: title,
            subtext: caliber,
            left: 0,
            top: 0,
            textStyle: {fontSize: 15},
            subtextStyle: {fontSize: 11, color: '#8a7f76'}
        };
    }

    function loadCanteenAvg() {
        getJson('/api/stat/canteenAvg').then(function (json) {
            renderCanteenAvg(json.code === 0 ? json.data : []);
        }).catch(function () {
            renderCanteenAvg([]);
        });
    }

    function renderCanteenAvg(list) {
        var chart = mount('chartCanteenAvg');
        if (!chart) {
            return;
        }
        if (!list || !list.length) {
            chart.setOption(emptyOption('各食堂均分', CALIBER_CANTEEN), true);
            return;
        }
        chart.setOption({
            title: baseTitle('各食堂均分', CALIBER_CANTEEN),
            tooltip: {trigger: 'axis', axisPointer: {type: 'shadow'}},
            grid: {left: 100, right: 48, top: 72, bottom: 24},
            xAxis: {type: 'value', min: 0, max: 5},
            yAxis: {
                type: 'category',
                inverse: true,
                data: list.map(function (v) {
                    return v.canteenName;
                })
            },
            series: [{
                type: 'bar',
                barMaxWidth: 18,
                data: list.map(function (v) {
                    return v.avgScore;
                }),
                label: {show: true, position: 'right'}
            }]
        }, true);
    }

    function loadTrend() {
        getJson('/api/stat/trend').then(function (json) {
            renderTrend(json.code === 0 ? json.data : []);
        }).catch(function () {
            renderTrend([]);
        });
    }

    function renderTrend(list) {
        var chart = mount('chartTrend');
        if (!chart) {
            return;
        }
        if (!list || !list.length) {
            chart.setOption(emptyOption('近 14 天评价趋势', CALIBER_TREND), true);
            return;
        }
        chart.setOption({
            title: baseTitle('近 14 天评价趋势', CALIBER_TREND),
            tooltip: {trigger: 'axis'},
            grid: {left: 48, right: 24, top: 72, bottom: 40},
            xAxis: {
                type: 'category',
                boundaryGap: false,
                data: list.map(function (v) {
                    return v.date;
                })
            },
            yAxis: {type: 'value', minInterval: 1},
            series: [{
                name: '评价数',
                type: 'line',
                smooth: true,
                areaStyle: {opacity: 0.12},
                data: list.map(function (v) {
                    return v.reviewCnt;
                })
            }]
        }, true);
    }

    function loadPickTop() {
        getJson('/api/stat/pickTop?limit=10').then(function (json) {
            renderPickTop(json.code === 0 ? json.data : []);
        }).catch(function () {
            renderPickTop([]);
        });
    }

    function renderPickTop(list) {
        var chart = mount('chartPickTop');
        if (!chart) {
            return;
        }
        if (!list || !list.length) {
            chart.setOption(emptyOption('近 7 天热度 Top 10', CALIBER_PICK), true);
            return;
        }
        chart.setOption({
            title: baseTitle('近 7 天热度 Top 10', CALIBER_PICK),
            tooltip: {trigger: 'axis', axisPointer: {type: 'shadow'}},
            grid: {left: 120, right: 48, top: 72, bottom: 24},
            xAxis: {type: 'value', minInterval: 1},
            yAxis: {
                type: 'category',
                inverse: true,
                data: list.map(function (v) {
                    return v.name;
                })
            },
            series: [{
                type: 'bar',
                barMaxWidth: 18,
                data: list.map(function (v) {
                    return v.pickCnt;
                }),
                label: {show: true, position: 'right'}
            }]
        }, true);
    }

    function loadScoreDist(dishId) {
        // 菜品下拉切换时按新 dishId 重载分布。
        if (!dishId) {
            return;
        }
        getJson('/api/dish/' + encodeURIComponent(dishId) + '/scoreDist').then(function (json) {
            renderScoreDist(json.code === 0 ? json.data : []);
        }).catch(function () {
            renderScoreDist([]);
        });
    }

    function renderScoreDist(list) {
        var chart = mount('chartScoreDist');
        if (!chart) {
            return;
        }
        if (!list || !list.length) {
            chart.setOption(emptyOption('评分分布', CALIBER_DIST), true);
            return;
        }
        chart.setOption({
            title: baseTitle('评分分布', CALIBER_DIST),
            tooltip: {trigger: 'axis', axisPointer: {type: 'shadow'}},
            grid: {left: 48, right: 24, top: 72, bottom: 32},
            xAxis: {
                type: 'category',
                data: list.map(function (v) {
                    return v.score + ' 星';
                })
            },
            yAxis: {type: 'value', minInterval: 1},
            series: [{
                type: 'bar',
                barMaxWidth: 42,
                data: list.map(function (v) {
                    return v.cnt;
                }),
                label: {show: true, position: 'top'}
            }]
        }, true);
    }
})();
