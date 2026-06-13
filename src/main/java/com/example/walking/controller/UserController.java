package com.example.walking.controller;

import com.example.walking.dto.UserDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final JdbcTemplate jdbcTemplate;

    public UserController(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    // 사용자 전체 조회
    // GET /api/users
    @GetMapping
    public List<UserDto> getAllUsers() {
        String sql = """
                SELECT user_id, user_name, preferred_region, preferred_difficulty, created_at
                FROM app_user
                ORDER BY created_at DESC
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new UserDto(
                rs.getString("user_id"),
                rs.getString("user_name"),
                rs.getString("preferred_region"),
                rs.getString("preferred_difficulty"),
                rs.getString("created_at")
        ));
    }

    // 특정 사용자 조회
    // GET /api/users/user_001
    @GetMapping("/{userId}")
    public List<UserDto> getUserById(@PathVariable String userId) {
        String sql = """
                SELECT user_id, user_name, preferred_region, preferred_difficulty, created_at
                FROM app_user
                WHERE user_id = ?
                """;

        return jdbcTemplate.query(sql, (rs, rowNum) -> new UserDto(
                rs.getString("user_id"),
                rs.getString("user_name"),
                rs.getString("preferred_region"),
                rs.getString("preferred_difficulty"),
                rs.getString("created_at")
        ), userId);
    }

    // 사용자 등록
    // POST /api/users
    @PostMapping
    public String createUser(@RequestBody UserDto userDto) {
        String sql = """
                INSERT INTO app_user(user_id, user_name, preferred_region, preferred_difficulty)
                VALUES (?, ?, ?, ?)
                """;

        jdbcTemplate.update(
                sql,
                userDto.getUserId(),
                userDto.getUserName(),
                userDto.getPreferredRegion(),
                userDto.getPreferredDifficulty()
        );

        return "사용자 등록 완료";
    }

    // 사용자 정보 수정
    // PUT /api/users/user_001
    @PutMapping("/{userId}")
    public String updateUser(
            @PathVariable String userId,
            @RequestBody UserDto userDto
    ) {
        String sql = """
                UPDATE app_user
                SET user_name = ?,
                    preferred_region = ?,
                    preferred_difficulty = ?
                WHERE user_id = ?
                """;

        int result = jdbcTemplate.update(
                sql,
                userDto.getUserName(),
                userDto.getPreferredRegion(),
                userDto.getPreferredDifficulty(),
                userId
        );

        if (result == 0) {
            return "수정할 사용자가 없습니다.";
        }

        return "사용자 정보 수정 완료";
    }

    // 사용자 삭제
// DELETE /api/users/user_001
    @DeleteMapping("/{userId}")
    public String deleteUser(@PathVariable String userId) {

        // 1. 해당 사용자의 즐겨찾기 삭제
        String deleteFavoriteSql = """
            DELETE FROM favorite_walk
            WHERE user_id = ?
            """;

        jdbcTemplate.update(deleteFavoriteSql, userId);

        // 2. 해당 사용자의 산책 기록 삭제
        String deleteVisitSql = """
            DELETE FROM visit_log
            WHERE user_id = ?
            """;

        jdbcTemplate.update(deleteVisitSql, userId);

        // 3. 사용자 삭제
        String deleteUserSql = """
            DELETE FROM app_user
            WHERE user_id = ?
            """;

        int result = jdbcTemplate.update(deleteUserSql, userId);

        if (result == 0) {
            return "삭제할 사용자가 없습니다.";
        }

        return "사용자 삭제 완료";
    }
}