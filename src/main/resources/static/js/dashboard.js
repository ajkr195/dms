document.addEventListener('DOMContentLoaded', async () => {
    const domainParam = new URLSearchParams(window.location.search).get('domainId') || '';
    const statsResp = await fetch(`/api/dashboard/stats${domainParam ? '?domainId=' + domainParam : ''}`);
    const stats = statsResp.ok ? await statsResp.json() : {
        totalDomains: 10, totalStores: 100, totalTypes: 10000, totalProperties: 50000,
        totalUsers: 3, activeUsers: 2, totalDocuments: 1, totalVersions: 2,
        storeChartLabels: ['DOM-01-STR-01'], storeChartCounts: [1]
    };

    const charts = {};
    const palette = ['#4f46e5', '#10b981', '#06b6d4', '#f59e0b', '#f43f5e', '#8b5cf6'];

    const blueprints = {
        primaryChart: {
            canvasId: 'primaryChartCanvas',
            type: 'bar',
            labels: stats.storeChartLabels,
            values: stats.storeChartCounts,
            label: 'Documents per Store'
        },
        secondaryChart: {
            canvasId: 'secondaryChartCanvas',
            type: 'doughnut',
            labels: ['Active Users', 'Pending Users', 'Documents', 'Versions'],
            values: [stats.activeUsers, Math.max(0, stats.totalUsers - stats.activeUsers), stats.totalDocuments, stats.totalVersions],
            label: 'Workspace Distribution'
        }
    };

    function renderChart(key, newType) {
        const bp = blueprints[key];
        if (!bp) return;
        if (newType) bp.type = newType;
        const canvas = document.getElementById(bp.canvasId);
        if (!canvas) return;
        if (charts[key]) charts[key].destroy();

        const isDark = document.documentElement.getAttribute('data-bs-theme') === 'dark';
        const textColor = isDark ? '#cbd5e1' : '#475569';
        const gridColor = isDark ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.06)';
        const isArea = bp.type === 'area';
        const chartJsType = isArea ? 'line' : bp.type;
        const isCircular = bp.type === 'pie' || bp.type === 'doughnut';

        charts[key] = new Chart(canvas.getContext('2d'), {
            type: chartJsType,
            data: {
                labels: bp.labels,
                datasets: [{
                    label: bp.label,
                    data: bp.values,
                    backgroundColor: isCircular ? palette : (isArea ? 'rgba(79,70,229,0.22)' : 'rgba(79,70,229,0.85)'),
                    borderColor: isCircular ? (isDark ? '#161e2e' : '#ffffff') : '#4f46e5',
                    borderWidth: 2,
                    fill: isArea,
                    tension: 0.35
                }]
            },
            options: {
                responsive: true,
                maintainAspectRatio: false,
                plugins: {
                    legend: { labels: { color: textColor } }
                },
                scales: isCircular ? {} : {
                    x: { ticks: { color: textColor }, grid: { color: gridColor } },
                    y: { beginAtZero: true, ticks: { color: textColor }, grid: { color: gridColor } }
                }
            }
        });
    }

    renderChart('primaryChart', 'bar');
    renderChart('secondaryChart', 'doughnut');

    document.querySelectorAll('.chart-type-pills').forEach((grp) => {
        const target = grp.getAttribute('data-chart-target');
        grp.querySelectorAll('button').forEach((btn) => {
            btn.addEventListener('click', () => {
                grp.querySelectorAll('button').forEach((b) => {
                    b.classList.remove('btn-primary', 'active');
                    b.classList.add('btn-outline-secondary');
                });
                btn.classList.remove('btn-outline-secondary');
                btn.classList.add('btn-primary', 'active');
                renderChart(target, btn.getAttribute('data-type'));
            });
        });
    });

    document.querySelectorAll('select[data-chart-target]').forEach((sel) => {
        sel.addEventListener('change', (e) => {
            renderChart(e.target.getAttribute('data-chart-target'), e.target.value);
        });
    });

    window.addEventListener('navatech:themeChanged', () => {
        renderChart('primaryChart');
        renderChart('secondaryChart');
    });
});
