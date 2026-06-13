package com.example.walking.dto;

public class WalkListDto {

    private String id;
    private String trailName;
    private String districtName;
    private double courseKm;
    private String water;
    private String toilet;

    public WalkListDto(String id, String trailName, String districtName,
                       double courseKm, String water, String toilet) {
        this.id = id;
        this.trailName = trailName;
        this.districtName = districtName;
        this.courseKm = courseKm;
        this.water = water;
        this.toilet = toilet;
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

    public double getCourseKm() {
        return courseKm;
    }

    public String getWater() {
        return water;
    }

    public String getToilet() {
        return toilet;
    }
}