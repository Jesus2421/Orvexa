package com.campossoft.Orvexa.organization.dto;

import com.campossoft.Orvexa.organization.enums.OrganizationStatus;

import java.time.OffsetDateTime;
import java.util.UUID;

public record OrganizationResponse(
        UUID id,
        String name,
        String taxId,
        OrganizationStatus status,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
