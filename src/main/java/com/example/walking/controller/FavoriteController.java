package com.example.walking.controller;

import com.example.walking.dto.FavoriteWalkDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/favorites")
public class FavoriteController {

    private final JdbcTemplate jdbcTemplate;

    public FavoriteController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 즐겨찾기 등록
    // POST /api/favorites
    @PostMapping
    public String addFavorite(@RequestBody java.util.Map<String, String> request) {

        String userId = request.get("userId");
        String id = request.get("id");

        if (userId == null || id == null) {
            return "userId와 id를 입력해야 합니다.";
        }

        String checkSql = """
            SELECT COUNT(*)
            FROM favorite_walk
            WHERE user_id = ?
              AND id = ?
            """;

        Integer count = jdbcTemplate.queryForObject(
                checkSql,
                Integer.class,
                userId,
                id
        );

        if (count != null && count > 0) {
            return "이미 즐겨찾기에 등록된 산책길입니다.";
        }

        String sql = """
            INSERT INTO favorite_walk(user_id, id)
            VALUES (?, ?)
            """;

        jdbcTemplate.update(sql, userId, id);

        return "즐겨찾기 등록 완료";
    }

    // 사용자별 즐겨찾기 목록 조회
    // GET /api/favorites/user_001
    @GetMapping("/{userId}")
    public List<FavoriteWalkDto> getFavoritesByUser(@PathVariable String userId) {

        String sql = """
                SELECT
                    f.favorite_id,
                    f.user_id,
                    f.id,
                    w1.trail_name,
                    w1.district_name,
                    w1.course_name,
                    w1.course_id,
                    w2.difficulty,
                    w2.course_km,
                    w2.minutes,
                    f.created_at AS favorite_created_at
                FROM favorite_walk f
                JOIN walk1 w1
                    ON f.id = w1.id
                JOIN walk2 w2
                    ON w1.id = w2.id
                    AND w1.course_id = w2.course_id
                WHERE f.user_id = ?
                ORDER BY f.created_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new FavoriteWalkDto(
                rs.getInt("favorite_id"),
                rs.getString("user_id"),
                rs.getString("id"),
                rs.getString("trail_name"),
                rs.getString("district_name"),
                rs.getString("course_name"),
                rs.getString("course_id"),
                rs.getString("difficulty"),
                rs.getDouble("course_km"),
                rs.getInt("minutes"),
                rs.getString("favorite_created_at")
        ), userId);
    }

    // 즐겨찾기 삭제
    // DELETE /api/favorites/1
    @DeleteMapping("/{favoriteId}")
    public String deleteFavorite(@PathVariable int favoriteId) {

        String sql = """
                DELETE FROM favorite_walk
                WHERE favorite_id = ?
                """;

        int result = jdbcTemplate.update(sql, favoriteId);

        if (result == 0) {
            return "삭제할 즐겨찾기가 없습니다.";
        }

        return "즐겨찾기 삭제 완료";
    }
}