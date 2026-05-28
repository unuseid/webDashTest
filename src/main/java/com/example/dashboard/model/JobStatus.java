package com.example.dashboard.model;

import java.util.List;

/**
 * 한 JobId의 전체 처리 현황.
 *  - jobId : Job 식별자
 *  - steps : 순서대로 정렬된 Step 목록 (보통 5개 정도)
 */
public record JobStatus(String jobId, List<JobStep> steps) {}
