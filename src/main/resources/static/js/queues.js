/* ============================================================
 *  queues.js
 *  GET /api/queues  →  Redis Queue 막대 그래프 렌더링
 *
 *  - 막대 높이는 컨테이너 안에서 가장 큰 queue 의 size 를 100% 로 잡고
 *    상대 비율로 계산합니다. (모든 큐가 0 이면 모두 0 높이)
 *  - 막대 클릭 시 하단 상세 영역에 items 목록을 표시합니다.
 * ============================================================ */

let lastQueuesData = [];

function renderQueues(queues) {
    const container = document.getElementById('queuesContainer');

    if (!Array.isArray(queues) || queues.length === 0) {
        container.innerHTML = '<div class="loading">표시할 큐가 없습니다.</div>';
        return;
    }

    lastQueuesData = queues;

    const maxSize = Math.max(1, ...queues.map(q => Number(q.size) || 0));

    const html = queues.map((q, idx) => {
        const size = Number(q.size) || 0;
        const heightPct = (size / maxSize) * 100;
        return `
            <div class="queue-bar-wrap">
                <div class="queue-bar-area">
                    <div class="queue-bar"
                         data-idx="${idx}"
                         style="height:${heightPct}%"
                         title="${escapeHtmlQ(q.name)} (${size})">
                        <span class="queue-bar-value">${size}</span>
                    </div>
                </div>
                <div class="queue-bar-label">${escapeHtmlQ(q.name)}</div>
            </div>`;
    }).join('');

    container.innerHTML = html;

    container.querySelectorAll('.queue-bar').forEach(el => {
        el.addEventListener('click', () => {
            const idx = Number(el.dataset.idx);
            showQueueDetail(lastQueuesData[idx]);
        });
    });
}

function showQueueDetail(queue) {
    if (!queue) return;
    document.getElementById('queueDetailName').textContent = `${queue.name}  (size: ${queue.size})`;
    const list = document.getElementById('queueDetailItems');
    if (!queue.items || queue.items.length === 0) {
        list.innerHTML = '<li style="list-style:none;color:#888;">(비어 있음)</li>';
    } else {
        list.innerHTML = queue.items.map(item => `<li>${escapeHtmlQ(item)}</li>`).join('');
    }
    document.getElementById('queueDetail').hidden = false;
}

async function refreshQueues() {
    try {
        const res = await fetch('/api/queues', { cache: 'no-store' });
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const data = await res.json();
        renderQueues(data);
    } catch (err) {
        document.getElementById('queuesContainer').innerHTML =
            `<div class="error">Queue 현황을 불러오지 못했습니다: ${escapeHtmlQ(err.message)}</div>`;
    }
}

function escapeHtmlQ(s) {
    return String(s ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}

// 상세 닫기 버튼 바인딩 (DOM 이 이미 있으므로 즉시 실행 가능)
document.addEventListener('DOMContentLoaded', () => {
    const closeBtn = document.getElementById('queueDetailClose');
    if (closeBtn) {
        closeBtn.addEventListener('click', () => {
            document.getElementById('queueDetail').hidden = true;
        });
    }
});
