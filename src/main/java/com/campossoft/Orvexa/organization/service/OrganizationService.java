
package com.campossoft.Orvexa.organization.service;

import com.campossoft.Orvexa.organization.entity.Organization;
import com.campossoft.Orvexa.organization.enums.OrganizationStatus;
import com.campossoft.Orvexa.organization.repository.OrganizationRepository;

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
    public Organization createOrganization(Organization organization) {

        if (organization.getName() == null ||
                organization.getName().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (organization.getName().length() > 150) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 150 caracteres");
        }

        if (organization.getTaxId() != null &&
                organizationRepository.existsByTaxId(organization.getTaxId())) {
            throw new IllegalArgumentException(
                    "Ya existe una organización con ese identificador fiscal");
        }

        organization.setStatus(Organization.OrganizationStatus.ACTIVE);

        return organizationRepository.save(organization);
    }

    // Buscar organización por ID
    @Transactional(readOnly = true)
    public Organization getOrganizationById(UUID id) {

        return organizationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Organización no encontrada"));
    }

    // Listar organizaciones
    @Transactional(readOnly = true)
    public List<Organization> getAllOrganizations() {
        return organizationRepository.findAll();
    }

    // Buscar por nombre
    @Transactional(readOnly = true)
    public List<Organization> searchOrganizations(String name) {

        if (name == null || name.isBlank()) {
            return organizationRepository.findAll();
        }

        return organizationRepository.findAllByNameContainingIgnoreCase(name);
    }

    // Filtrar por estado
    @Transactional(readOnly = true)
    public List<Organization> getOrganizationsByStatus(
            OrganizationStatus status) {

        return organizationRepository.findAll().stream()
                .filter(organization -> organization.getStatus() != null
                    && status != null
                    && organization.getStatus().name().equals(status.name()))
            .toList();
    }

    // Actualizar organización
    public Organization updateOrganization(
            UUID id, Organization updatedOrganization) {

        Organization existing = getOrganizationById(id);

        if (updatedOrganization.getName() == null ||
                updatedOrganization.getName().isBlank()) {
            throw new IllegalArgumentException("El nombre es obligatorio");
        }

        if (updatedOrganization.getName().length() > 150) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 150 caracteres");
        }

        String newTaxId = updatedOrganization.getTaxId();

        if (newTaxId != null &&
                !newTaxId.equals(existing.getTaxId()) &&
                organizationRepository.existsByTaxId(newTaxId)) {
            throw new IllegalArgumentException(
                    "Ya existe una organización con ese identificador fiscal");
        }

        existing.setName(updatedOrganization.getName().trim());
        existing.setTaxId(newTaxId);

        return organizationRepository.save(existing);
    }

    // Cambiar estado
    public Organization changeOrganizationStatus(
            UUID id, com.campossoft.Orvexa.organization.enums.OrganizationStatus status) {

        Organization organization = getOrganizationById(id);

        if (status == null) {
            throw new IllegalArgumentException("El estado es obligatorio");
        }

        organization.setStatus(Organization.OrganizationStatus.valueOf(status.name()));

        return organizationRepository.save(organization);
    }
}
