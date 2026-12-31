package com.campossoft.orvexa.users.repository;

import com.campossoft.orvexa.users.entity.OrganizationMembership;
import com.campossoft.orvexa.users.enums.OrganizationRole;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OrganizationMembershipRepository
        extends JpaRepository<OrganizationMembership, UUID> {

    Optional<OrganizationMembership> findByUser_IdAndOrganization_IdAndActiveTrue(
            UUID userId,
            UUID organizationId);

    Optional<OrganizationMembership> findByUser_IdAndOrganization_Id(
            UUID userId,
            UUID organizationId);

    List<OrganizationMembership> findAllByOrganization_IdAndActiveTrue(UUID organizationId);

    List<OrganizationMembership> findAllByUser_IdAndActiveTrue(UUID userId);

    long countByOrganization_IdAndRoleAndActiveTrue(UUID organizationId, OrganizationRole role);
}
