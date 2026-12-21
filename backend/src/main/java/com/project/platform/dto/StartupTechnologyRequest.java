package com.project.platform.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class StartupTechnologyRequest {

    @NotBlank
    @Size(max = 100)
    private String technologyName;

    public String getTechnologyName() { return technologyName; }
    public void setTechnologyName(String technologyName) { this.technologyName = technologyName; }
}