# Admin Dashboard

특정 어플리케이션의 운영 현황을 보기 위한 **간단한 Spring Boot 관리자 대시보드**입니다.
화면은 두 개:

1. **처리 Step 현황** — DB(JDBC) 에서 가져온 각 Job 의 STEP 진행 상태를
   `JOBID: ok--ok--processing--ㅇ--ㅇ` 형태로 리스트 출력
2. **Redis Queue 현황** — 5 개 Redis 큐의 `LRANGE` 결과를 막대 그래프로 출력

UI/통신 코드는 모두 만들어 두었고, **실제 데이터 조회는 두 Controller 의 TODO 블록만
채우면 됩니다.** mock 데이터가 들어있어서 DB/Redis 없이도 바로 화면을 띄워 볼 수 있습니다.

---

## 1. 디렉터리 구조

```
.
├── pom.xml
├── README.md
└── src/main/
    ├── java/com/example/dashboard/
    │   ├── DashboardApplication.java
    │   ├── controller/
    │   │   ├── PageController.java          # "/" → index.html 렌더
    │   │   ├── JobStatusController.java     # ★ 여기에 DB 코드 채우기
    │   │   └── RedisQueueController.java    # ★ 여기에 Redis 코드 채우기
    │   └── model/
    │       ├── JobStatus.java
    │       ├── JobStep.java
    │       └── QueueInfo.java
    └── resources/
        ├── application.yml                  # 포트/DB/Redis 설정
        ├── templates/
        │   └── index.html                   # 한 페이지에 두 섹션
        └── static/
            ├── css/dashboard.css
            └── js/
                ├── jobs.js                  # /api/jobs 호출 + 렌더
                ├── queues.js                # /api/queues 호출 + 렌더
                └── app.js                   # 자동 새로고침 / 수동 새로고침
```

---

## 2. 실행 방법

### 사전 요구
- JDK 17 이상
- Maven 3.9+ (또는 IDE 의 Maven 사용)

### 명령
```bash
# 프로젝트 루트에서
./mvnw spring-boot:run        # (mvnw 없으면 mvn 으로)
# 또는
mvn spring-boot:run
```

브라우저에서 <http://localhost:8080> 접속.

> 기본 설정은 DB/Redis 연결 없이도 뜨도록 자동설정을 꺼놨습니다 (`application.yml` 참고).
> 그 상태에서도 mock 데이터로 UI 가 정상 동작하므로 먼저 화면을 띄워 보세요.

---

## 3. 실제 DB/Redis 연결하기

### 3-1. `application.yml` 수정
```yaml
spring:
  # 아래 두 줄 삭제 (자동설정을 다시 켭니다)
  autoconfigure:
    exclude:
      - org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration
      - org.springframework.boot.autoconfigure.data.redis.RedisAutoConfiguration

  # 주석 풀고 환경에 맞게 채우기
  datasource:
    url: jdbc:mysql://localhost:3306/yourdb
    username: youruser
    password: yourpass
    driver-class-name: com.mysql.cj.jdbc.Driver

  data:
    redis:
      host: localhost
      port: 6379
```

### 3-2. `pom.xml` 에 JDBC 드라이버 의존성 추가
사용하는 DB 에 맞게 한 줄만 주석 해제 / 교체하세요 (`pom.xml` 안 예시 참고).
예: MySQL → `mysql-connector-j`, PostgreSQL → `postgresql`, Oracle → `ojdbc11` 등.

### 3-3. `JobStatusController.java` 채우기
파일 위치: `src/main/java/com/example/dashboard/controller/JobStatusController.java`

```java
@RestController
@RequestMapping("/api/jobs")
public class JobStatusController {

    private final JdbcTemplate jdbc;
    public JobStatusController(JdbcTemplate jdbc) { this.jdbc = jdbc; }

    @GetMapping
    public List<JobStatus> getJobs() {
        // 예시 — 실제 테이블/컬럼명에 맞게 수정
        String sql = """
            SELECT job_id, step_name, status, processed_at
              FROM job_step_status
             ORDER BY job_id, step_seq
            """;

        Map<String, List<JobStep>> byJob = new LinkedHashMap<>();
        jdbc.query(sql, rs -> {
            String jobId = rs.getString("job_id");
            JobStep step = new JobStep(
                    rs.getString("step_name"),
                    rs.getString("status"),
                    rs.getTimestamp("processed_at") == null
                            ? null
                            : rs.getTimestamp("processed_at").toLocalDateTime().toString()
            );
            byJob.computeIfAbsent(jobId, k -> new ArrayList<>()).add(step);
        });

        return byJob.entrySet().stream()
                .map(e -> new JobStatus(e.getKey(), e.getValue()))
                .toList();
    }
}
```

**반환 JSON 구조는 절대 바꾸지 마세요** (프런트가 이 형태를 기대):
```json
[
  {
    "jobId": "JOB-001",
    "steps": [
      { "name": "STEP1", "status": "OK",         "processedAt": "2026-05-28T10:00:00" },
      { "name": "STEP2", "status": "PROCESSING", "processedAt": null },
      { "name": "STEP3", "status": "PENDING",    "processedAt": null }
    ]
  }
]
```
`status` 는 `OK | PROCESSING | PENDING | FAIL` 중 하나여야 합니다(대소문자 무관).

### 3-4. `RedisQueueController.java` 채우기
파일 위치: `src/main/java/com/example/dashboard/controller/RedisQueueController.java`

```java
@RestController
@RequestMapping("/api/queues")
public class RedisQueueController {

    private static final List<String> QUEUE_NAMES = List.of(
            "queue:ingest", "queue:parse", "queue:enrich",
            "queue:persist", "queue:notify");

    private final StringRedisTemplate redis;
    public RedisQueueController(StringRedisTemplate redis) { this.redis = redis; }

    @GetMapping
    public List<QueueInfo> getQueues() {
        List<QueueInfo> result = new ArrayList<>();
        for (String name : QUEUE_NAMES) {
            List<String> items = redis.opsForList().range(name, 0, -1);
            if (items == null) items = List.of();
            // 항목이 너무 많으면 잘라서 전달
            List<String> preview = items.size() > 100 ? items.subList(0, 100) : items;
            result.add(new QueueInfo(name, items.size(), preview));
        }
        return result;
    }
}
```

큐 이름 목록(`QUEUE_NAMES`)을 실제 환경에 맞게 수정하세요.

---

## 4. 화면 수정하기

| 수정하고 싶은 것 | 파일 |
|---|---|
| 색상/여백/막대 스타일 | `src/main/resources/static/css/dashboard.css` |
| Job 행 표시 형식 (예: `ㅇ` → 다른 기호) | `static/js/jobs.js` 의 `renderJobs()` |
| 막대 그래프 동작 (정렬·정상치 등) | `static/js/queues.js` 의 `renderQueues()` |
| 페이지 레이아웃 / 추가 섹션 | `templates/index.html` |
| 자동 새로고침 주기 옵션 | `templates/index.html` 의 `<select id="refreshInterval">` |
| 포트 변경 | `application.yml` 의 `server.port` |

UI 코드는 빌드 도구 없이 **vanilla JS + CSS** 만 사용했기 때문에,
파일을 저장하고 브라우저를 새로고침하면 바로 반영됩니다
(템플릿 캐시는 `spring.thymeleaf.cache: false` 로 꺼져 있습니다).

---

## 5. API 요약

| Method | Path | 설명 |
|---|---|---|
| GET | `/` | 대시보드 페이지 |
| GET | `/api/jobs` | Job 처리 STEP 현황 JSON |
| GET | `/api/queues` | Redis Queue 현황 JSON |

---

## 6. 다음에 추가하면 좋은 것들 (선택)
- Spring Security 로 관리자 로그인
- 큐별 임계치 초과 시 색상 경고 (예: size > 100 이면 빨간 막대)
- Job 검색/필터 (jobId 입력박스)
- WebSocket (SSE) 로 폴링 대신 푸시 갱신
