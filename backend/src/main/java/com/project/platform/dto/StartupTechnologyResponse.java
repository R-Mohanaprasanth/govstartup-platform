package com.project.platform.dto;

import java.util.UUID;

public record StartupTechnologyResponse(
        UUID id,
        String technologyName
) {
}