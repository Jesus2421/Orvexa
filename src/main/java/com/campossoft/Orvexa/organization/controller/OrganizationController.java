
package com.campossoft.Orvexa.organization.controller;

import com.campossoft.Orvexa.organization.entity.Organization;
import com.campossoft.Orvexa.organization.enums.OrganizationStatus;
import com.campossoft.Orvexa.organization.service.OrganizationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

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
    public ResponseEntity<Organization> createOrganization(
            @RequestBody Organization organization) {

        Organization created =
                organizationService.createOrganization(organization);

        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // Consultar organización por ID
    @GetMapping("/{id}")
    public ResponseEntity<Organization> getOrganizationById(
            @PathVariable UUID id) {

        return ResponseEntity.ok(
                organizationService.getOrganizationById(id));
    }

    // Listar organizaciones
    @GetMapping
    public ResponseEntity<List<Organization>> getAllOrganizations() {

        return ResponseEntity.ok(
                organizationService.getAllOrganizations());
    }

    // Buscar por nombre
    @GetMapping("/search")
    public ResponseEntity<List<Organization>> searchOrganizations(
            @RequestParam String name) {

        return ResponseEntity.ok(
                organizationService.searchOrganizations(name));
    }

    // Filtrar por estado
    @GetMapping("/status/{status}")
    public ResponseEntity<List<Organization>> getOrganizationsByStatus(
            @PathVariable OrganizationStatus status) {

        return ResponseEntity.ok(
                organizationService.getOrganizationsByStatus(status));
    }

    // Actualizar organización
    @PutMapping("/{id}")
    public ResponseEntity<Organization> updateOrganization(
            @PathVariable UUID id,
            @RequestBody Organization organization) {

        return ResponseEntity.ok(
                organizationService.updateOrganization(id, organization));
    }

    // Cambiar estado
    @PatchMapping("/{id}/status")
    public ResponseEntity<Organization> changeOrganizationStatus(
            @PathVariable UUID id,
            @RequestParam OrganizationStatus status) {

        return ResponseEntity.ok(
                organizationService.changeOrganizationStatus(id, status));
    }
}
