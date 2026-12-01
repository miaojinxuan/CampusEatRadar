/**
 * M14 干饭画像六维雷达。
 * 容器写法：<div data-taste-radar data-values="72,45,81,60,20,55"
 *               data-labels="辣力,肉食,性价比,尝鲜,夜宵,健康"></div>
 * CSP 禁止内联脚本，数值走 data-*，本文件外置加载。
 */
(function () {
    'use strict';

    function toValues(raw, length) {
        var values = [];
        if (raw) {
            raw.split(',').forEach(function (item) {
                var value = parseInt(item, 10);
                values.push(isNaN(value) ? 50 : Math.max(0, Math.min(100, value)));
            });
        }
        while (values.length < length) {
            values.push(50);
        }
        return values.slice(0, length);
    }

    function boot() {
        if (!window.echarts) {
            return;
        }
        var nodes = document.querySelectorAll('[data-taste-radar]');
        if (!nodes.length) {
            return;
        }
        var charts = [];
        Array.prototype.forEach.call(nodes, function (node) {
            var labels = (node.getAttribute('data-labels') || '辣力,肉食,性价比,尝鲜,夜宵,健康').split(',');
            var values = toValues(node.getAttribute('data-values'), labels.length);
            var indicator = labels.map(function (name) {
                return { name: name, max: 100 };
            });
            var chart = echarts.init(node, null, { renderer: 'canvas' });
            chart.setOption({
                tooltip: { trigger: 'item' },
                radar: {
                    radius: '64%',
                    splitNumber: 4,
                    indicator: indicator,
                    axisName: { color: '#7a7068', fontSize: 12 },
                    splitLine: { lineStyle: { color: '#e8dfd4' } },
                    splitArea: { areaStyle: { color: ['#fffdfa', '#fdf6ef'] } },
                    axisLine: { lineStyle: { color: '#e8dfd4' } }
                },
                series: [{
                    type: 'radar',
                    symbol: 'circle',
                    symbolSize: 5,
                    lineStyle: { color: '#e85d2a', width: 2 },
                    itemStyle: { color: '#e85d2a' },
                    areaStyle: { color: 'rgba(232, 93, 42, 0.22)' },
                    data: [{ value: values, name: '干饭画像' }]
                }]
            });
            charts.push(chart);
        });
        window.addEventListener('resize', function () {
            charts.forEach(function (chart) {
                chart.resize();
            });
        });
    }

    if (document.readyState === 'loading') {
        document.addEventListener('DOMContentLoaded', boot);
    } else {
        boot();
    }
})();
