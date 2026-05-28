/* ============================================================
 *  app.js
 *  - 두 섹션(jobs / queues) 갱신을 한꺼번에 트리거
 *  - 상단 컨트롤(자동 새로고침 주기, 수동 새로고침) 연결
 * ============================================================ */

let refreshTimer = null;

function refreshAll() {
    refreshJobs();
    refreshQueues();
    const el = document.getElementById('lastUpdated');
    if (el) el.textContent = '최근 갱신: ' + new Date().toLocaleTimeString();
}

function applyInterval(intervalMs) {
    if (refreshTimer) {
        clearInterval(refreshTimer);
        refreshTimer = null;
    }
    if (intervalMs > 0) {
        refreshTimer = setInterval(refreshAll, intervalMs);
    }
}

document.addEventListener('DOMContentLoaded', () => {
    const sel = document.getElementById('refreshInterval');
    const btn = document.getElementById('refreshNow');

    sel.addEventListener('change', () => applyInterval(Number(sel.value)));
    btn.addEventListener('click', refreshAll);

    refreshAll();
    applyInterval(Number(sel.value));
});
