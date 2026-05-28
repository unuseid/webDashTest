package com.example.dashboard.controller;

import com.example.dashboard.model.QueueInfo;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Redis Queue 현황 API.
 *
 *  ▶ 사용자가 채울 부분
 *    아래 getQueues() 안의 "TODO" 블록을 StringRedisTemplate 으로 LRANGE 한 결과로 바꾸세요.
 *    반환 타입(List<QueueInfo>)과 JSON 구조는 그대로 유지해야 프런트가 동작합니다.
 *
 *  ▶ 프런트가 기대하는 JSON 형태 (GET /api/queues)
 *    [
 *      { "name": "queue:ingest",  "size": 12, "items": ["...", "..."] },
 *      { "name": "queue:parse",   "size":  4, "items": ["...", "..."] },
 *      { "name": "queue:enrich",  "size":  0, "items": [] },
 *      { "name": "queue:persist", "size": 33, "items": ["..."] },
 *      { "name": "queue:notify",  "size":  7, "items": ["..."] }
 *    ]
 *
 *  ▶ size 는 막대 그래프 높이, items 는 막대 클릭 시 상세 보기에 사용됩니다.
 *    items 가 너무 많으면 앞쪽 N개만 잘라서 보내세요. (예: subList(0, Math.min(50, list.size())))
 */
@RestController
@RequestMapping("/api/queues")
public class RedisQueueController {

    /** 모니터링할 큐 이름. 실제 환경에 맞춰 수정하세요. */
    private static final List<String> QUEUE_NAMES = List.of(
            "queue:ingest",
            "queue:parse",
            "queue:enrich",
            "queue:persist",
            "queue:notify"
    );

    // 예시: private final StringRedisTemplate redis;
    // 예시: public RedisQueueController(StringRedisTemplate redis) { this.redis = redis; }

    @GetMapping
    public List<QueueInfo> getQueues() {
        // ============================================================
        // TODO: 여기를 실제 Redis 조회 로직으로 교체하세요.
        //
        // 예시 (의사 코드):
        //   List<QueueInfo> result = new ArrayList<>();
        //   for (String name : QUEUE_NAMES) {
        //       List<String> items = redis.opsForList().range(name, 0, -1);
        //       long size = (items == null) ? 0 : items.size();
        //       result.add(new QueueInfo(name, size, items == null ? List.of() : items));
        //   }
        //   return result;
        // ============================================================
        return mockData();
    }

    /** 프런트 동작 확인용 더미 데이터. 실제 구현 후 삭제해도 됩니다. */
    private List<QueueInfo> mockData() {
        return List.of(
                new QueueInfo("queue:ingest",  12, List.of("msg-1", "msg-2", "msg-3")),
                new QueueInfo("queue:parse",    4, List.of("msg-a", "msg-b")),
                new QueueInfo("queue:enrich",   0, List.of()),
                new QueueInfo("queue:persist", 33, List.of("row-100", "row-101", "row-102")),
                new QueueInfo("queue:notify",   7, List.of("noti-1"))
        );
    }
}
