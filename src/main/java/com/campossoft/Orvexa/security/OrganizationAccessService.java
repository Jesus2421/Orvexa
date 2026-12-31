package com.campossoft.orvexa.security;

import com.campossoft.orvexa.users.entity.OrganizationMembership;
import com.campossoft.orvexa.users.entity.User;
import com.campossoft.orvexa.users.enums.OrganizationRole;
import com.campossoft.orvexa.users.repository.OrganizationMembershipRepository;
import com.campossoft.orvexa.users.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.UUID;

@Service
public class OrganizationAccessService {

    private final UserRepository userRepository;
    private final OrganizationMembershipRepository membershipRepository;

    public OrganizationAccessService(
            UserRepository userRepository,
            OrganizationMembershipRepository membershipRepository) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null
                || !authentication.isAuthenticated()
                || authentication instanceof AnonymousAuthenticationToken) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Autenticación requerida");
        }

        return userRepository.findByEmailIgnoreCase(authentication.getName())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.UNAUTHORIZED,
                        "La cuenta autenticada no existe"));
    }

    public OrganizationMembership requireMember(UUID organizationId, User user) {
        return membershipRepository
                .findByUser_IdAndOrganization_IdAndActiveTrue(user.getId(), organizationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.FORBIDDEN,
                        "No perteneces a esta organización"));
    }

    public OrganizationMembership requireManager(UUID organizationId, User user) {
        OrganizationMembership membership = requireMember(organizationId, user);
        if (membership.getRole() != OrganizationRole.OWNER
                && membership.getRole() != OrganizationRole.ADMIN) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Se requiere rol OWNER o ADMIN");
        }
        return membership;
    }
}
