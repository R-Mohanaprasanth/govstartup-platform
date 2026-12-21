package com.project.platform.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StartupRequest {

    @NotBlank
    @Size(max = 200)
    private String name;

    @NotBlank
    @Size(max = 50)
    private String registrationNumber;

    @Size(max = 30)
    private String dpiitNumber;

    @NotBlank
    @Size(max = 100)
    private String sector;

    @Min(1900)
    @Max(2100)
    private Short foundedYear;

    @Min(1)
    private Integer teamSize;

    @Size(max = 80)
    private String city;

    @Size(max = 60)
    private String state;

    @Size(max = 255)
    private String website;

    @NotBlank
    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getRegistrationNumber() { return registrationNumber; }
    public void setRegistrationNumber(String registrationNumber) { this.registrationNumber = registrationNumber; }

    public String getDpiitNumber() { return dpiitNumber; }
    public void setDpiitNumber(String dpiitNumber) { this.dpiitNumber = dpiitNumber; }

    public String getSector() { return sector; }
    public void setSector(String sector) { this.sector = sector; }

    public Short getFoundedYear() { return foundedYear; }
    public void setFoundedYear(Short foundedYear) { this.foundedYear = foundedYear; }

    public Integer getTeamSize() { return teamSize; }
    public void setTeamSize(Integer teamSize) { this.teamSize = teamSize; }

    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getWebsite() { return website; }
    public void setWebsite(String website) { this.website = website; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}