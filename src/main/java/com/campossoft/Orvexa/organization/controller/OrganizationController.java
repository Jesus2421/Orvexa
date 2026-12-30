
package com.campossoft.Orvexa.organization.controller;

import com.campossoft.Orvexa.organization.dto.CreateOrganizationRequest;
import com.campossoft.Orvexa.organization.dto.OrganizationResponse;
import com.campossoft.Orvexa.organization.dto.UpdateOrganizationRequest;
import com.campossoft.Orvexa.organization.enums.OrganizationStatus;
import com.campossoft.Orvexa.organization.service.OrganizationService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/organizations")
public class OrganizationController {

    private final OrganizationService organizationService;

    public OrganizationController(OrganizationService organizationService) {
        this.organizationService = organizationService;
    }

    // Crear organización
    @PostMapping
    public ResponseEntity<OrganizationResponse> createOrganization(
            @Valid @RequestBody CreateOrganizationRequest request) {
        OrganizationResponse created =
                organizationService.createOrganization(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();

        return ResponseEntity.created(location).body(created);
    }

    // Consultar organización por ID
    @GetMapping("/{id}")
    public ResponseEntity<OrganizationResponse> getOrganizationById(
            @PathVariable UUID id) {
        return ResponseEntity.ok(
                organizationService.getOrganizationById(id));
    }

    // Listar organizaciones
    @GetMapping
    public ResponseEntity<List<OrganizationResponse>> getAllOrganizations() {
        return ResponseEntity.ok(
                organizationService.getAllOrganizations());
    }

    // Buscar por nombre
    @GetMapping("/search")
    public ResponseEntity<List<OrganizationResponse>> searchOrganizations(
            @RequestParam(required = false) String name) {
        return ResponseEntity.ok(
                organizationService.searchOrganizations(name));
    }

    // Filtrar por estado
    @GetMapping("/status/{status}")
    public ResponseEntity<List<OrganizationResponse>> getOrganizationsByStatus(
            @PathVariable OrganizationStatus status) {
        return ResponseEntity.ok(
                organizationService.getOrganizationsByStatus(status));
    }

    // Actualizar organización
    @PutMapping("/{id}")
    public ResponseEntity<OrganizationResponse> updateOrganization(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateOrganizationRequest request) {
        return ResponseEntity.ok(
                organizationService.updateOrganization(id, request));
    }

    // Cambiar estado
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrganizationResponse> changeOrganizationStatus(
            @PathVariable UUID id,
            @RequestParam OrganizationStatus status) {
        return ResponseEntity.ok(
                organizationService.changeOrganizationStatus(id, status));
    }
}
