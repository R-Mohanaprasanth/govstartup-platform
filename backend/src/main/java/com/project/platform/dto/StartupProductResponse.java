package com.project.platform.dto;

import java.util.UUID;

public class StartupProductResponse {

    private UUID id;
    private String name;
    private String description;
    private String stage;

    public StartupProductResponse(
            UUID id, String name, String description, String stage) {
        this.id = id;
        this.name = name;
        this.description = description;
        this.stage = stage;
    }

    public UUID getId() { return id; }
    public String getName() { return name; }
    public String getDescription() { return description; }
    public String getStage() { return stage; }
}