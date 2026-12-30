
package com.campossoft.Orvexa.organization.repository;

import com.campossoft.Orvexa.organization.entity.Organization;
import com.campossoft.Orvexa.organization.enums.OrganizationStatus;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrganizationRepository extends JpaRepository<Organization, UUID> {

    Optional<Organization> findByTaxId(String taxId);

    boolean existsByTaxId(String taxId);

    List<Organization> findAllByNameContainingIgnoreCase(String name);

    List<Organization> findAllByStatus(OrganizationStatus status);
}
