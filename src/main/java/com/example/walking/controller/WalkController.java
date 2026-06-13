package com.example.walking.controller;

import com.example.walking.dto.WalkListDto;
import com.example.walking.dto.WalkDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/walks")
public class WalkController {

    private final JdbcTemplate jdbcTemplate;

    public WalkController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private final String BASE_SELECT = """
        SELECT
            w1.id,
            w1.trail_name,
            w1.district_name,
            w1.course_name,
            w1.course_id,
            w1.course_desc,

            w2.difficulty,
            w2.course_km,
            w2.hour,
            w2.minute,
            w2.minutes,
            w2.water,
            w2.toilet,

            w3.address,
            w3.lat,
            w3.lng,

            COALESCE(v.current_users, 0) AS current_users

        FROM walk1 w1
        JOIN walk2 w2
            ON w1.id = w2.id
            AND w1.course_id = w2.course_id
        JOIN walk3 w3
            ON w1.id = w3.id
            AND w1.course_id = w3.course_id
        LEFT JOIN (
            SELECT
                id,
                COUNT(*) AS current_users
            FROM visit_log
            WHERE exit_time IS NULL
            GROUP BY id
        ) v
            ON w1.id = v.id
        """;

    // 산책길 전체 조회
    @GetMapping
    public List<WalkListDto> getAllWalks() {
        String sql = """
            SELECT
                w1.id,
                w1.trail_name,
                w1.district_name,
                w2.course_km,
                w2.water,
                w2.toilet
            FROM walk1 w1
            JOIN walk2 w2
                ON w1.id = w2.id
                AND w1.course_id = w2.course_id
            ORDER BY CAST(SUBSTRING(w1.id, 2) AS UNSIGNED)
            """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new WalkListDto(
                rs.getString("id"),
                rs.getString("trail_name"),
                rs.getString("district_name"),
                rs.getDouble("course_km"),
                rs.getString("water"),
                rs.getString("toilet")
        ));
    }

    // 산책길 ID 기준 조회
    @GetMapping("/{id}")
    public List<WalkDto> getWalkById(@PathVariable String id) {
        String sql = BASE_SELECT + """
                WHERE w1.id = ?
                """;

        return jdbcTemplate.query(sql, this::mapToWalkDto, id);
    }

    // 지역 검색
    @GetMapping("/search")
    public List<WalkDto> searchWalks(
            @RequestParam String region
    ) {
        String sql = BASE_SELECT + """
            WHERE w1.district_name LIKE ?
            LIMIT 30
            """;

        return jdbcTemplate.query(
                sql,
                this::mapToWalkDto,
                "%" + region + "%"
        );
    }

    // 편의시설 기준 검색
    @GetMapping("/filter")
    public List<WalkDto> filterWalks(
            @RequestParam(required = false) String water,
            @RequestParam(required = false) String toilet
    ) {
        StringBuilder sql = new StringBuilder(BASE_SELECT);
        sql.append(" WHERE 1=1 ");

        List<Object> params = new ArrayList<>();

        if (water != null && !water.isBlank()) {
            sql.append(" AND w2.water = ? ");
            params.add(water);
        }

        if (toilet != null && !toilet.isBlank()) {
            sql.append(" AND w2.toilet = ? ");
            params.add(toilet);
        }

        sql.append(" LIMIT 30 ");

        return jdbcTemplate.query(sql.toString(), this::mapToWalkDto, params.toArray());
    }

    // 저장 프로시저 기반 조건 추천
    @GetMapping("/recommend")
    public List<WalkDto> recommendWalks(
            @RequestParam String region,
            @RequestParam String difficulty,
            @RequestParam int maxMinutes
    ) {
        String sql = "CALL RecommendWalkCourse(?, ?, ?)";

        return jdbcTemplate.query(sql, this::mapToWalkDto, region, difficulty, maxMinutes);
    }

    private WalkDto mapToWalkDto(java.sql.ResultSet rs, int rowNum) throws java.sql.SQLException {
        return new WalkDto(
                rs.getString("id"),
                rs.getString("trail_name"),
                rs.getString("district_name"),
                rs.getString("course_name"),
                rs.getString("course_id"),
                rs.getString("course_desc"),

                rs.getString("difficulty"),
                rs.getDouble("course_km"),
                rs.getInt("hour"),
                rs.getInt("minute"),
                rs.getInt("minutes"),
                rs.getString("water"),
                rs.getString("toilet"),

                rs.getString("address"),
                rs.getDouble("lat"),
                rs.getDouble("lng"),

                rs.getLong("current_users")
        );
    }

    // 사용자 맞춤 산책길 추천
// 예: /api/walks/recommend/user/user_001?maxMinutes=120
    @GetMapping("/recommend/user/{userId}")
    public Map<String, Object> recommendWalksByUser(
            @PathVariable String userId,
            @RequestParam(defaultValue = "120") int maxMinutes
    ) {
        String userSql = """
            SELECT preferred_region, preferred_difficulty
            FROM app_user
            WHERE user_id = ?
            """;

        List<Map<String, Object>> users = jdbcTemplate.queryForList(userSql, userId);

        if (users.isEmpty()) {
            return Map.of(
                    "message", "사용자를 찾을 수 없습니다.",
                    "userId", userId
            );
        }

        Map<String, Object> user = users.get(0);

        String preferredRegion = (String) user.get("preferred_region");
        String preferredDifficulty = (String) user.get("preferred_difficulty");

        if (preferredRegion == null || preferredRegion.isBlank()
                || preferredDifficulty == null || preferredDifficulty.isBlank()) {
            return Map.of(
                    "message", "사용자의 선호 지역 또는 선호 난이도가 설정되어 있지 않습니다.",
                    "userId", userId
            );
        }

        String sql = "CALL RecommendWalkCourse(?, ?, ?)";

        List<WalkDto> recommendations = jdbcTemplate.query(
                sql,
                this::mapToWalkDto,
                preferredRegion,
                preferredDifficulty,
                maxMinutes
        );

        return Map.of(
                "userId", userId,
                "preferredRegion", preferredRegion,
                "preferredDifficulty", preferredDifficulty,
                "maxMinutes", maxMinutes,
                "recommendations", recommendations
        );
    }
}