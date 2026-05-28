package com.example.dashboard.model;

import java.util.List;

/**
 * 한 Redis 큐의 현황.
 *  - name  : 큐 이름 (Redis key)
 *  - size  : 큐 길이 (막대 그래프 높이로 사용)
 *  - items : LRANGE 0 -1 결과 (상세 보기용, 너무 많으면 잘라서 전달 권장)
 */
public record QueueInfo(String name, long size, List<String> items) {}
