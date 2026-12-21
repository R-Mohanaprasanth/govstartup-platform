package com.project.platform.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class GovernmentDepartmentRequest {

    @NotBlank
    @Size(max = 200)
    private String name;

    @Size(max = 200)
    private String ministry;

    @NotBlank
    private String level;

    @Size(max = 60)
    private String state;

    @NotBlank
    @Email
    @Size(max = 254)
    private String contactEmail;

    @Size(max = 20)
    private String contactPhone;

    private String description;

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getMinistry() { return ministry; }
    public void setMinistry(String ministry) { this.ministry = ministry; }

    public String getLevel() { return level; }
    public void setLevel(String level) { this.level = level; }

    public String getState() { return state; }
    public void setState(String state) { this.state = state; }

    public String getContactEmail() { return contactEmail; }
    public void setContactEmail(String contactEmail) { this.contactEmail = contactEmail; }

    public String getContactPhone() { return contactPhone; }
    public void setContactPhone(String contactPhone) { this.contactPhone = contactPhone; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}