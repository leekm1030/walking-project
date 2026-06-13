package com.example.walking.dto;

public class FavoriteWalkDto {

    private int favoriteId;
    private String userId;
    private String id;

    private String trailName;
    private String districtName;
    private String courseName;
    private String courseId;

    private String difficulty;
    private double courseKm;
    private int minutes;

    private String createdAt;

    public FavoriteWalkDto() {
    }

    public FavoriteWalkDto(int favoriteId, String userId, String id,
                           String trailName, String districtName,
                           String courseName, String courseId,
                           String difficulty, double courseKm, int minutes,
                           String createdAt) {
        this.favoriteId = favoriteId;
        this.userId = userId;
        this.id = id;
        this.trailName = trailName;
        this.districtName = districtName;
        this.courseName = courseName;
        this.courseId = courseId;
        this.difficulty = difficulty;
        this.courseKm = courseKm;
        this.minutes = minutes;
        this.createdAt = createdAt;
    }

    public int getFavoriteId() {
        return favoriteId;
    }

    public void setFavoriteId(int favoriteId) {
        this.favoriteId = favoriteId;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getTrailName() {
        return trailName;
    }

    public void setTrailName(String trailName) {
        this.trailName = trailName;
    }

    public String getDistrictName() {
        return districtName;
    }

    public void setDistrictName(String districtName) {
        this.districtName = districtName;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public String getCourseId() {
        return courseId;
    }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public void setDifficulty(String difficulty) {
        this.difficulty = difficulty;
    }

    public double getCourseKm() {
        return courseKm;
    }

    public void setCourseKm(double courseKm) {
        this.courseKm = courseKm;
    }

    public int getMinutes() {
        return minutes;
    }

    public void setMinutes(int minutes) {
        this.minutes = minutes;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}