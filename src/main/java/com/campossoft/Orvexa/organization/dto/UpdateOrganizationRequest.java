package com.campossoft.Orvexa.organization.dto;

import com.campossoft.Orvexa.organization.enums.OrganizationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateOrganizationRequest(
        @NotBlank @Size(max = 150) String name,
        @Size(max = 30) String taxId,
        @NotNull OrganizationStatus status) {
}
