package com.campossoft.orvexa.users.dto;

import com.campossoft.orvexa.users.enums.OrganizationRole;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrganizationMemberResponse(
        UUID userId,
        String email,
        String firstName,
        String lastName,
        boolean enabled,
        OrganizationRole role,
        LocalDateTime joinedAt) {
}
