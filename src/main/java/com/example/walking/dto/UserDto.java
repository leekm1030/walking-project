package com.example.walking.dto;

public class UserDto {

    private String userId;
    private String userName;
    private String preferredRegion;
    private String preferredDifficulty;
    private String createdAt;

    public UserDto() {
    }

    public UserDto(String userId, String userName, String preferredRegion,
                   String preferredDifficulty, String createdAt) {
        this.userId = userId;
        this.userName = userName;
        this.preferredRegion = preferredRegion;
        this.preferredDifficulty = preferredDifficulty;
        this.createdAt = createdAt;
    }

    public String getUserId() {
        return userId;
    }

    public String getUserName() {
        return userName;
    }

    public String getPreferredRegion() {
        return preferredRegion;
    }

    public String getPreferredDifficulty() {
        return preferredDifficulty;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public void setPreferredRegion(String preferredRegion) {
        this.preferredRegion = preferredRegion;
    }

    public void setPreferredDifficulty(String preferredDifficulty) {
        this.preferredDifficulty = preferredDifficulty;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
