package com.project.platform.dto;

import java.time.Instant;
import java.util.UUID;

public class AdminVerificationResponse {

    private UUID id;
    private String type;
    private String name;
    private String registrationNumber;
    private String ownerName;
    private String ownerEmail;
    private String verificationStatus;
    private String verificationRemarks;
    private Instant verifiedAt;

    public AdminVerificationResponse(
            UUID id,
            String type,
            String name,
            String registrationNumber,
            String ownerName,
            String ownerEmail,
            String verificationStatus,
            String verificationRemarks,
            Instant verifiedAt) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.registrationNumber = registrationNumber;
        this.ownerName = ownerName;
        this.ownerEmail = ownerEmail;
        this.verificationStatus = verificationStatus;
        this.verificationRemarks = verificationRemarks;
        this.verifiedAt = verifiedAt;
    }

    public UUID getId() { return id; }
    public String getType() { return type; }
    public String getName() { return name; }
    public String getRegistrationNumber() { return registrationNumber; }
    public String getOwnerName() { return ownerName; }
    public String getOwnerEmail() { return ownerEmail; }
    public String getVerificationStatus() { return verificationStatus; }
    public String getVerificationRemarks() { return verificationRemarks; }
    public Instant getVerifiedAt() { return verifiedAt; }
}
