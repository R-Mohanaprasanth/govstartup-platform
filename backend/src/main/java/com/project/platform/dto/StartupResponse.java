package com.project.platform.dto;

import java.util.UUID;

public class StartupResponse {

    private UUID id;
    private String name;
    private String registrationNumber;
    private String dpiitNumber;
    private String sector;
    private Short foundedYear;
    private Integer teamSize;
    private String city;
    private String state;
    private String website;
    private String description;

    public StartupResponse(
            UUID id, String name, String registrationNumber,
            String dpiitNumber, String sector, Short foundedYear,
            Integer teamSize, String city, String state,
            String website, String description) {
        this.id = id;
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.dpiitNumber = dpiitNumber;
        this.sector = sector;
        this.foundedYear = foundedYear;
        this.teamSize = teamSize;
        this.city = city;
        this.state = state;
        this.website = website;
        this.description = description;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getRegistrationNumber() { return registrationNumber; }
    public String getDpiitNumber() { return dpiitNumber; }
    public String getSector() { return sector; }
    public Short getFoundedYear() { return foundedYear; }
    public Integer getTeamSize() { return teamSize; }
    public String getCity() { return city; }
    public String getState() { return state; }
    public String getWebsite() { return website; }
    public String getDescription() { return description; }
}