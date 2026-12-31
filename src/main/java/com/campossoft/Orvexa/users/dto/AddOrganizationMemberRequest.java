package com.campossoft.orvexa.users.dto;

import com.campossoft.orvexa.users.enums.OrganizationRole;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class AddOrganizationMemberRequest {

    @NotBlank
    @Email
    @Size(max = 255)
    private String email;

    @NotNull
    private OrganizationRole role;

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public OrganizationRole getRole() {
        return role;
    }

    public void setRole(OrganizationRole role) {
        this.role = role;
    }
}
