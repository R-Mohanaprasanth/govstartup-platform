package com.project.platform.dto;

import java.util.UUID;

public class GovernmentDepartmentResponse {

    private UUID id;
    private String name;
    private String ministry;
    private String level;
    private String state;
    private String contactEmail;
    private String contactPhone;
    private String description;

    public GovernmentDepartmentResponse(
            UUID id, String name, String ministry, String level,
            String state, String contactEmail, String contactPhone,
            String description) {
        this.id = id;
        this.name = name;
        this.ministry = ministry;
        this.level = level;
        this.state = state;
        this.contactEmail = contactEmail;
        this.contactPhone = contactPhone;
        this.description = description;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getMinistry() { return ministry; }
    public String getLevel() { return level; }
    public String getState() { return state; }
    public String getContactEmail() { return contactEmail; }
    public String getContactPhone() { return contactPhone; }
    public String getDescription() { return description; }
}