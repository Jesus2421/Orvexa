package com.campossoft.orvexa.users.controller;

import com.campossoft.orvexa.users.dto.UserRequest;
import com.campossoft.orvexa.users.dto.UserResponse;
import com.campossoft.orvexa.users.dto.UserUpdateRequest;
import com.campossoft.orvexa.users.dto.AddOrganizationMemberRequest;
import com.campossoft.orvexa.users.dto.OrganizationMemberResponse;
import com.campossoft.orvexa.users.service.UserService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping("/api/users")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(
            @Valid @RequestBody UserRequest request) {

        return userService.createUser(request);
    }

    @GetMapping("/api/users/me")
    public UserResponse getCurrentUser() {
        return userService.getCurrentUser();
    }

    @PutMapping("/api/users/me")
    public UserResponse updateCurrentUser(
            @Valid @RequestBody UserUpdateRequest request) {
        return userService.updateCurrentUser(request);
    }

    @GetMapping("/api/organizations/{organizationId}/users")
    public List<OrganizationMemberResponse> getOrganizationMembers(
            @PathVariable UUID organizationId) {
        return userService.getOrganizationMembers(organizationId);
    }

    @PostMapping("/api/organizations/{organizationId}/users")
    @ResponseStatus(HttpStatus.CREATED)
    public OrganizationMemberResponse addOrganizationMember(
            @PathVariable UUID organizationId,
            @Valid @RequestBody AddOrganizationMemberRequest request) {
        return userService.addOrganizationMember(organizationId, request);
    }

    @GetMapping("/api/organizations/{organizationId}/users/{userId}")
    public OrganizationMemberResponse getOrganizationMember(
            @PathVariable UUID organizationId,
            @PathVariable UUID userId) {
        return userService.getOrganizationMember(organizationId, userId);
    }

    @PutMapping("/api/organizations/{organizationId}/users/{userId}")
    public OrganizationMemberResponse updateOrganizationMember(
            @PathVariable UUID organizationId,
            @PathVariable UUID userId,
            @Valid @RequestBody UserUpdateRequest request) {
        return userService.updateOrganizationMember(organizationId, userId, request);
    }

    @DeleteMapping("/api/organizations/{organizationId}/users/{userId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deactivateOrganizationMember(
            @PathVariable UUID organizationId,
            @PathVariable UUID userId) {
        userService.deactivateOrganizationMember(organizationId, userId);
    }
}
