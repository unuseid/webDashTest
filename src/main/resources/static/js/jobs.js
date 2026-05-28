/* ============================================================
 *  jobs.js
 *  GET /api/jobs  →  처리 Step 현황 렌더링
 *
 *  스타일/표시 형식을 바꾸려면 renderJobs() 안의 HTML 생성 부분만
 *  수정하면 됩니다. 데이터 구조는 JobStatusController 의 주석 참고.
 * ============================================================ */

/** 서버 응답을 화면에 그리는 함수. */
function renderJobs(jobs) {
    const container = document.getElementById('jobsContainer');

    if (!Array.isArray(jobs) || jobs.length === 0) {
        container.innerHTML = '<div class="loading">표시할 Job 이 없습니다.</div>';
        return;
    }

    const html = jobs.map(job => {
        const stepsHtml = job.steps.map((step, idx) => {
            const status = (step.status || 'PENDING').toUpperCase();
            const cls = status.toLowerCase();
            // 사용자가 요청한 표시: 미처리는 "ㅇ", 그 외는 상태명
            const label = (status === 'PENDING') ? 'ㅇ' : status.toLowerCase();
            const tooltip = step.processedAt
                ? `${step.name} · ${status} · ${step.processedAt}`
                : `${step.name} · ${status}`;
            const sep = (idx > 0) ? '<span class="step-sep">--</span>' : '';
            return `${sep}<span class="step ${cls}" title="${escapeHtml(tooltip)}">${escapeHtml(label)}</span>`;
        }).join('');

        return `
            <div class="job-row">
                <div class="job-id">${escapeHtml(job.jobId)}</div>
                <div class="job-steps">${stepsHtml}</div>
            </div>`;
    }).join('');

    container.innerHTML = html;
}

/** /api/jobs 를 호출해서 화면을 갱신. */
async function refreshJobs() {
    try {
        const res = await fetch('/api/jobs', { cache: 'no-store' });
        if (!res.ok) throw new Error(`HTTP ${res.status}`);
        const data = await res.json();
        renderJobs(data);
    } catch (err) {
        document.getElementById('jobsContainer').innerHTML =
            `<div class="error">Job 현황을 불러오지 못했습니다: ${escapeHtml(err.message)}</div>`;
    }
}

/** XSS 방지를 위한 간단한 HTML escape. */
function escapeHtml(s) {
    return String(s ?? '')
        .replaceAll('&', '&amp;')
        .replaceAll('<', '&lt;')
        .replaceAll('>', '&gt;')
        .replaceAll('"', '&quot;')
        .replaceAll("'", '&#39;');
}
