package com.example.walking.dto;

public class WalkDto {

    private String id;
    private String trailName;
    private String districtName;
    private String courseName;
    private String courseId;
    private String courseDesc;

    private String difficulty;
    private double courseKm;
    private int hour;
    private int minute;
    private int minutes;
    private String water;
    private String toilet;

    private String address;
    private double lat;
    private double lng;

    private long currentUsers;

    public WalkDto(String id, String trailName, String districtName,
                   String courseName, String courseId, String courseDesc,
                   String difficulty, double courseKm, int hour, int minute,
                   int minutes, String water, String toilet,
                   String address, double lat, double lng,
                   long currentUsers) {
        this.id = id;
        this.trailName = trailName;
        this.districtName = districtName;
        this.courseName = courseName;
        this.courseId = courseId;
        this.courseDesc = courseDesc;
        this.difficulty = difficulty;
        this.courseKm = courseKm;
        this.hour = hour;
        this.minute = minute;
        this.minutes = minutes;
        this.water = water;
        this.toilet = toilet;
        this.address = address;
        this.lat = lat;
        this.lng = lng;
        this.currentUsers = currentUsers;
    }

    public String getId() {
        return id;
    }

    public String getTrailName() {
        return trailName;
    }

    public String getDistrictName() {
        return districtName;
    }

    public String getCourseName() {
        return courseName;
    }

    public String getCourseId() {
        return courseId;
    }

    public String getCourseDesc() {
        return courseDesc;
    }

    public String getDifficulty() {
        return difficulty;
    }

    public double getCourseKm() {
        return courseKm;
    }

    public int getHour() {
        return hour;
    }

    public int getMinute() {
        return minute;
    }

    public int getMinutes() {
        return minutes;
    }

    public String getWater() {
        return water;
    }

    public String getToilet() {
        return toilet;
    }

    public String getAddress() {
        return address;
    }

    public double getLat() {
        return lat;
    }

    public double getLng() {
        return lng;
    }

    public long getCurrentUsers() {
        return currentUsers;
    }
}