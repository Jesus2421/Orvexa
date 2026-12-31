
package com.campossoft.orvexa.organization.service;

import com.campossoft.orvexa.organization.dto.CreateOrganizationRequest;
import com.campossoft.orvexa.organization.dto.OrganizationResponse;
import com.campossoft.orvexa.organization.dto.UpdateOrganizationRequest;
import com.campossoft.orvexa.organization.entity.Organization;
import com.campossoft.orvexa.organization.enums.OrganizationStatus;
import com.campossoft.orvexa.organization.repository.OrganizationRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class OrganizationService {

    private final OrganizationRepository organizationRepository;

    public OrganizationService(OrganizationRepository organizationRepository) {
        this.organizationRepository = organizationRepository;
    }

    // Crear organización
    public OrganizationResponse createOrganization(
            CreateOrganizationRequest request) {
        Organization organization = new Organization();
        organization.setName(request.name().trim());
        organization.setTaxId(normalizeOrganizationTaxId(request.taxId()));
        organization.setStatus(OrganizationStatus.ACTIVE);

        ensureTaxIdAvailable(organization.getTaxId(), null);
        return toResponse(save(organization));
    }

    // Buscar organización por ID
    @Transactional(readOnly = true)
    public OrganizationResponse getOrganizationById(UUID id) {
        return toResponse(findOrganization(id));
    }

    // Listar organizaciones
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getAllOrganizations() {
        return organizationRepository.findAll().stream()
                .map(this::toResponse)
                .toList();
    }

    // Buscar por nombre
    @Transactional(readOnly = true)
    public List<OrganizationResponse> searchOrganizations(String name) {
        if (name == null || name.isBlank()) {
            return getAllOrganizations();
        }

        return organizationRepository.findAllByNameContainingIgnoreCase(name)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    // Filtrar por estado
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getOrganizationsByStatus(
            OrganizationStatus status) {
        return organizationRepository.findAllByStatus(status).stream()
                .map(this::toResponse)
                .toList();
    }

    // Actualizar organización
    public OrganizationResponse updateOrganization(
            UUID id, UpdateOrganizationRequest request) {
        Organization existing = findOrganization(id);
        String newTaxId = normalizeOrganizationTaxId(request.taxId());
        ensureTaxIdAvailable(newTaxId, id);

        existing.setName(request.name().trim());
        existing.setTaxId(newTaxId);
        existing.setStatus(request.status());

        return toResponse(save(existing));
    }

    // Cambiar estado
    public OrganizationResponse changeOrganizationStatus(
            UUID id, OrganizationStatus status) {
        Organization organization = findOrganization(id);
        organization.setStatus(status);
        return toResponse(save(organization));
    }

    private Organization findOrganization(UUID id) {
        return organizationRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Organización no encontrada"));
    }

    private void ensureTaxIdAvailable(String taxId, UUID currentOrganizationId) {
        if (taxId == null || !organizationRepository.existsByTaxId(taxId)) {
            return;
        }

        boolean belongsToCurrentOrganization = currentOrganizationId != null
                && organizationRepository.findByTaxId(taxId)
                        .map(organization -> organization.getId()
                                .equals(currentOrganizationId))
                        .orElse(false);

        if (!belongsToCurrentOrganization) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Ya existe una organización con ese identificador fiscal");
        }
    }

    private Organization save(Organization organization) {
        try {
            return organizationRepository.saveAndFlush(organization);
        } catch (DataIntegrityViolationException exception) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Los datos entran en conflicto con una organización existente",
                    exception);
        }
    }

    private String normalizeOrganizationTaxId(String taxId) {
        if (taxId == null || taxId.isBlank()) {
            return null;
        }

        return taxId.trim();
    }

    private OrganizationResponse toResponse(Organization organization) {
        return new OrganizationResponse(
                organization.getId(),
                organization.getName(),
                organization.getTaxId(),
                organization.getStatus(),
                organization.getCreatedAt(),
                organization.getUpdatedAt());
    }
}
