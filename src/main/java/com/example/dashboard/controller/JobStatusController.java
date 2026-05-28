package com.example.dashboard.controller;

import com.example.dashboard.model.JobStatus;
import com.example.dashboard.model.JobStep;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Job 처리 STEP 현황 API.
 *
 *  ▶ 사용자가 채울 부분
 *    아래 getJobs() 안의 "TODO" 블록을 JdbcTemplate 으로 DB 조회한 결과로 바꾸세요.
 *    반환 타입(List<JobStatus>)과 JSON 구조는 그대로 유지해야 프런트가 동작합니다.
 *
 *  ▶ 프런트가 기대하는 JSON 형태 (GET /api/jobs)
 *    [
 *      {
 *        "jobId": "JOB-001",
 *        "steps": [
 *          { "name": "STEP1", "status": "OK",         "processedAt": "2026-05-28T10:00:00" },
 *          { "name": "STEP2", "status": "OK",         "processedAt": "2026-05-28T10:01:00" },
 *          { "name": "STEP3", "status": "PROCESSING", "processedAt": null },
 *          { "name": "STEP4", "status": "PENDING",    "processedAt": null },
 *          { "name": "STEP5", "status": "PENDING",    "processedAt": null }
 *        ]
 *      },
 *      ...
 *    ]
 *
 *  ▶ status 값
 *    "OK" | "PROCESSING" | "PENDING" | "FAIL"
 *    (대소문자 무관 — 프런트에서 toUpperCase 후 비교)
 */
@RestController
@RequestMapping("/api/jobs")
public class JobStatusController {

    // 예시: private final JdbcTemplate jdbc;
    // 예시: public JobStatusController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public List<JobStatus> getJobs() {
        // ============================================================
        // TODO: 여기를 실제 DB 조회 로직으로 교체하세요.
        //
        // 예시 (의사 코드):
        //   String sql = "SELECT job_id, step_name, status, processed_at " +
        //                "FROM job_step_status ORDER BY job_id, step_seq";
        //   List<Map<String,Object>> rows = jdbc.queryForList(sql);
        //   // rows 를 jobId 별로 grouping 해서 List<JobStatus> 로 변환
        // ============================================================
        return mockData();
    }

    /** 프런트 동작 확인용 더미 데이터. 실제 구현 후 삭제해도 됩니다. */
    private List<JobStatus> mockData() {
        return List.of(
                new JobStatus("JOB-001", List.of(
                        new JobStep("STEP1", "OK",         "2026-05-28T10:00:00"),
                        new JobStep("STEP2", "OK",         "2026-05-28T10:01:12"),
                        new JobStep("STEP3", "PROCESSING", null),
                        new JobStep("STEP4", "PENDING",    null),
                        new JobStep("STEP5", "PENDING",    null)
                )),
                new JobStatus("JOB-002", List.of(
                        new JobStep("STEP1", "OK", "2026-05-28T09:50:00"),
                        new JobStep("STEP2", "OK", "2026-05-28T09:51:00"),
                        new JobStep("STEP3", "OK", "2026-05-28T09:52:30"),
                        new JobStep("STEP4", "OK", "2026-05-28T09:53:10"),
                        new JobStep("STEP5", "OK", "2026-05-28T09:54:00")
                )),
                new JobStatus("JOB-003", List.of(
                        new JobStep("STEP1", "OK",      "2026-05-28T10:05:00"),
                        new JobStep("STEP2", "FAIL",    "2026-05-28T10:06:11"),
                        new JobStep("STEP3", "PENDING", null),
                        new JobStep("STEP4", "PENDING", null),
                        new JobStep("STEP5", "PENDING", null)
                ))
        );
    }
}
