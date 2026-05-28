package com.example.dashboard.model;

/**
 * 한 Job의 한 Step 상태.
 *  - name        : 스텝 이름 (예: "STEP1")
 *  - status      : "OK" | "PROCESSING" | "PENDING" | "FAIL" 중 하나
 *  - processedAt : 처리 일시 (ISO-8601 문자열, 미처리면 null)
 */
public record JobStep(String name, String status, String processedAt) {}
