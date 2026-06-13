package com.example.walking.controller;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/visits")
public class VisitController {

    private final JdbcTemplate jdbcTemplate;

    public VisitController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 산책 시작
    // POST /api/visits/start
    @PostMapping("/start")
    public String startVisit(@RequestBody Map<String, String> request) {

        String userId = request.get("userId");
        String id = request.get("id");

        if (userId == null || id == null) {
            return "userId와 id를 입력해야 합니다.";
        }

        String checkSql = """
                SELECT COUNT(*)
                FROM visit_log
                WHERE user_id = ?
                  AND id = ?
                  AND exit_time IS NULL
                """;

        Integer count = jdbcTemplate.queryForObject(
                checkSql,
                Integer.class,
                userId,
                id
        );

        if (count != null && count > 0) {
            return "이미 산책 중인 기록이 있습니다.";
        }

        String sql = """
                INSERT INTO visit_log(user_id, id)
                VALUES (?, ?)
                """;

        jdbcTemplate.update(sql, userId, id);

        return "산책 시작 기록 완료";
    }

    // 산책 종료
    // PUT /api/visits/end
    @PutMapping("/end")
    public String endVisit(@RequestBody Map<String, String> request) {

        String userId = request.get("userId");
        String id = request.get("id");

        if (userId == null || id == null) {
            return "userId와 id를 입력해야 합니다.";
        }

        String sql = """
                UPDATE visit_log
                SET exit_time = NOW()
                WHERE user_id = ?
                  AND id = ?
                  AND exit_time IS NULL
                """;

        int result = jdbcTemplate.update(sql, userId, id);

        if (result == 0) {
            return "종료할 산책 기록이 없습니다.";
        }

        return "산책 종료 처리 완료";
    }

    // 현재 산책 중인 사람 수 전체 조회
    // GET /api/visits/current
    @GetMapping("/current")
    public List<Map<String, Object>> getCurrentUsers() {

        String sql = """
                SELECT
                    w1.id,
                    w1.trail_name,
                    w1.district_name,
                    COUNT(DISTINCT v.log_id) AS current_users
                FROM walk1 w1
                LEFT JOIN visit_log v
                    ON w1.id = v.id
                    AND v.exit_time IS NULL
                GROUP BY
                    w1.id,
                    w1.trail_name,
                    w1.district_name
                HAVING current_users > 0
                ORDER BY current_users DESC
                """;

        return jdbcTemplate.queryForList(sql);
    }

    // 특정 산책길 현재 산책 중인 사람 수 조회
    // GET /api/visits/current/k001
    @GetMapping("/current/{id}")
    public Map<String, Object> getCurrentUsersByWalkId(@PathVariable String id) {

        String sql = """
                SELECT
                    w1.id,
                    w1.trail_name,
                    w1.district_name,
                    COUNT(DISTINCT v.log_id) AS current_users
                FROM walk1 w1
                LEFT JOIN visit_log v
                    ON w1.id = v.id
                    AND v.exit_time IS NULL
                WHERE w1.id = ?
                GROUP BY
                    w1.id,
                    w1.trail_name,
                    w1.district_name
                LIMIT 1
                """;

        return jdbcTemplate.queryForMap(sql, id);
    }
}