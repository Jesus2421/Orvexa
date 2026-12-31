
package com.campossoft.orvexa.organization.service;

import com.campossoft.orvexa.organization.dto.CreateOrganizationRequest;
import com.campossoft.orvexa.organization.dto.OrganizationResponse;
import com.campossoft.orvexa.organization.dto.UpdateOrganizationRequest;
import com.campossoft.orvexa.organization.entity.Organization;
import com.campossoft.orvexa.organization.enums.OrganizationStatus;
import com.campossoft.orvexa.organization.repository.OrganizationRepository;
import com.campossoft.orvexa.security.OrganizationAccessService;
import com.campossoft.orvexa.users.entity.OrganizationMembership;
import com.campossoft.orvexa.users.entity.User;
import com.campossoft.orvexa.users.enums.OrganizationRole;
import com.campossoft.orvexa.users.repository.OrganizationMembershipRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@Transactional
public class OrganizationService {

    private final OrganizationRepository organizationRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final OrganizationAccessService organizationAccessService;

    public OrganizationService(
            OrganizationRepository organizationRepository,
            OrganizationMembershipRepository membershipRepository,
            OrganizationAccessService organizationAccessService) {
        this.organizationRepository = organizationRepository;
        this.membershipRepository = membershipRepository;
        this.organizationAccessService = organizationAccessService;
    }

    // Crear organización
    public OrganizationResponse createOrganization(
            CreateOrganizationRequest request) {
        User currentUser = organizationAccessService.currentUser();
        Organization organization = new Organization();
        organization.setName(request.name().trim());
        organization.setTaxId(normalizeOrganizationTaxId(request.taxId()));
        organization.setStatus(OrganizationStatus.ACTIVE);

        ensureTaxIdAvailable(organization.getTaxId(), null);
        Organization savedOrganization = save(organization);
        OrganizationMembership ownerMembership = new OrganizationMembership();
        ownerMembership.setUser(currentUser);
        ownerMembership.setOrganization(savedOrganization);
        ownerMembership.setRole(OrganizationRole.OWNER);
        membershipRepository.saveAndFlush(ownerMembership);
        return toResponse(savedOrganization);
    }

    // Buscar organización por ID
    @Transactional(readOnly = true)
    public OrganizationResponse getOrganizationById(UUID id) {
        organizationAccessService.requireMember(id, organizationAccessService.currentUser());
        return toResponse(findOrganization(id));
    }

    // Listar organizaciones
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getAllOrganizations() {
        User currentUser = organizationAccessService.currentUser();
        return membershipRepository.findAllByUser_IdAndActiveTrue(currentUser.getId()).stream()
                .map(OrganizationMembership::getOrganization)
                .map(this::toResponse)
                .toList();
    }

    // Buscar por nombre
    @Transactional(readOnly = true)
    public List<OrganizationResponse> searchOrganizations(String name) {
        String query = name == null ? "" : name.trim();
        String normalizedQuery = query.toLowerCase(Locale.ROOT);
        return getAllOrganizations().stream()
                .filter(organization -> normalizedQuery.isEmpty()
                        || organization.name().toLowerCase(Locale.ROOT).contains(normalizedQuery))
                .toList();
    }

    // Filtrar por estado
    @Transactional(readOnly = true)
    public List<OrganizationResponse> getOrganizationsByStatus(
            OrganizationStatus status) {
        return getAllOrganizations().stream()
                .filter(organization -> organization.status() == status)
                .toList();
    }

    // Actualizar organización
    public OrganizationResponse updateOrganization(
            UUID id, UpdateOrganizationRequest request) {
        organizationAccessService.requireManager(id, organizationAccessService.currentUser());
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
        organizationAccessService.requireManager(id, organizationAccessService.currentUser());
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
