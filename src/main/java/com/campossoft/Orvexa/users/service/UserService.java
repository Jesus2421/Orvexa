package com.campossoft.orvexa.users.service;

import com.campossoft.orvexa.users.dto.UserRequest;
import com.campossoft.orvexa.users.dto.UserResponse;
import com.campossoft.orvexa.users.dto.UserUpdateRequest;
import com.campossoft.orvexa.users.dto.AddOrganizationMemberRequest;
import com.campossoft.orvexa.users.dto.OrganizationMemberResponse;
import com.campossoft.orvexa.users.entity.OrganizationMembership;
import com.campossoft.orvexa.users.entity.User;
import com.campossoft.orvexa.users.enums.OrganizationRole;
import com.campossoft.orvexa.users.repository.OrganizationMembershipRepository;
import com.campossoft.orvexa.users.repository.UserRepository;
import com.campossoft.orvexa.security.OrganizationAccessService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class UserService {

    private final UserRepository userRepository;
    private final OrganizationMembershipRepository membershipRepository;
    private final OrganizationAccessService organizationAccessService;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            OrganizationMembershipRepository membershipRepository,
            OrganizationAccessService organizationAccessService,
            PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.membershipRepository = membershipRepository;
        this.organizationAccessService = organizationAccessService;
        this.passwordEncoder = passwordEncoder;
    }

    public UserResponse createUser(UserRequest request) {
        User user = new User();
        user.setEmail(request.getEmail().trim().toLowerCase());
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
        user.setPasswordHash(
            passwordEncoder.encode(request.getPassword())
        );

        return mapToResponse(saveNewUser(user));
    }

    @Transactional(readOnly = true)
    public UserResponse getCurrentUser() {
        return mapToResponse(organizationAccessService.currentUser());
    }

    public UserResponse updateCurrentUser(UserUpdateRequest request) {
        User user = organizationAccessService.currentUser();
        updateName(user, request);
        return mapToResponse(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public List<OrganizationMemberResponse> getOrganizationMembers(UUID organizationId) {
        User currentUser = organizationAccessService.currentUser();
        organizationAccessService.requireMember(organizationId, currentUser);

        return membershipRepository.findAllByOrganization_IdAndActiveTrue(organizationId)
            .stream()
            .map(this::mapToMemberResponse)
            .toList();
    }

    @Transactional(readOnly = true)
    public OrganizationMemberResponse getOrganizationMember(UUID organizationId, UUID userId) {
        User currentUser = organizationAccessService.currentUser();
        organizationAccessService.requireMember(organizationId, currentUser);
        return mapToMemberResponse(findActiveMembership(organizationId, userId));
    }

    public OrganizationMemberResponse addOrganizationMember(
            UUID organizationId,
            AddOrganizationMemberRequest request) {
        User currentUser = organizationAccessService.currentUser();
        OrganizationMembership actorMembership =
                organizationAccessService.requireManager(organizationId, currentUser);
        User user = userRepository.findByEmailIgnoreCase(request.getEmail().trim())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "No existe una cuenta con ese correo"));
        if (!user.isEnabled()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "La cuenta está desactivada");
        }
        if (request.getRole() == OrganizationRole.OWNER
                && actorMembership.getRole() != OrganizationRole.OWNER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo OWNER puede asignar el rol OWNER");
        }

        var existingMembership = membershipRepository
                .findByUser_IdAndOrganization_Id(user.getId(), organizationId);
        if (existingMembership.isPresent() && existingMembership.get().isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El usuario ya pertenece a esta organización");
        }
        OrganizationMembership membership = existingMembership
                .orElseGet(OrganizationMembership::new);
        membership.setUser(user);
        membership.setOrganization(actorMembership.getOrganization());
        membership.setRole(request.getRole());
        membership.setActive(true);

        try {
            return mapToMemberResponse(membershipRepository.saveAndFlush(membership));
        } catch (DataIntegrityViolationException exception) {
            if (isUniqueConstraintViolation(exception)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El usuario ya pertenece a esta organización",
                        exception);
            }
            throw exception;
        }
    }

    public OrganizationMemberResponse updateOrganizationMember(
            UUID organizationId,
            UUID userId,
            UserUpdateRequest request) {
        User currentUser = organizationAccessService.currentUser();
        organizationAccessService.requireManager(organizationId, currentUser);
        OrganizationMembership membership = findActiveMembership(organizationId, userId);
        updateName(membership.getUser(), request);
        userRepository.save(membership.getUser());
        return mapToMemberResponse(membership);
    }

    public void deactivateOrganizationMember(UUID organizationId, UUID userId) {
        User currentUser = organizationAccessService.currentUser();
        OrganizationMembership actorMembership =
                organizationAccessService.requireManager(organizationId, currentUser);
        OrganizationMembership target = findActiveMembership(organizationId, userId);

        if (target.getRole() == OrganizationRole.OWNER
                && actorMembership.getRole() != OrganizationRole.OWNER) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Solo OWNER puede desactivar a otro OWNER");
        }
        if (target.getRole() == OrganizationRole.OWNER
                && membershipRepository.countByOrganization_IdAndRoleAndActiveTrue(
                        organizationId, OrganizationRole.OWNER) == 1) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No se puede desactivar al último OWNER de la organización");
        }

        target.setActive(false);
        membershipRepository.save(target);
        User targetUser = target.getUser();
        if (membershipRepository.findAllByUser_IdAndActiveTrue(targetUser.getId()).isEmpty()) {
            targetUser.setEnabled(false);
            userRepository.save(targetUser);
        }
    }

    private User saveNewUser(User user) {
        if (userRepository.existsByEmailIgnoreCase(user.getEmail())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "El correo electrónico ya está registrado");
        }
        try {
            return userRepository.saveAndFlush(user);
        } catch (DataIntegrityViolationException exception) {
            if (isUniqueConstraintViolation(exception)) {
                throw new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "El correo electrónico ya está registrado",
                        exception);
            }
            throw exception;
        }
    }

    private boolean isUniqueConstraintViolation(DataIntegrityViolationException exception) {
        Throwable cause = exception;
        while (cause != null) {
            if (cause instanceof org.hibernate.exception.ConstraintViolationException violation) {
                return "23505".equals(violation.getSQLState());
            }
            cause = cause.getCause();
        }
        return false;
    }

    private OrganizationMembership findActiveMembership(UUID organizationId, UUID userId) {
        return membershipRepository
                .findByUser_IdAndOrganization_IdAndActiveTrue(userId, organizationId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Membresía no encontrada"));
    }

    private void updateName(User user, UserUpdateRequest request) {
        user.setFirstName(request.getFirstName().trim());
        user.setLastName(request.getLastName().trim());
    }

    private UserResponse mapToResponse(User user) {
        UserResponse response = new UserResponse();
        response.setId(user.getId());
        response.setEmail(user.getEmail());
        response.setFirstName(user.getFirstName());
        response.setLastName(user.getLastName());
        response.setEnabled(user.isEnabled());
        response.setCreatedAt(user.getCreatedAt());
        return response;
    }

    private OrganizationMemberResponse mapToMemberResponse(OrganizationMembership membership) {
        User user = membership.getUser();
        return new OrganizationMemberResponse(
                user.getId(),
                user.getEmail(),
                user.getFirstName(),
                user.getLastName(),
                user.isEnabled(),
                membership.getRole(),
                membership.getCreatedAt());
    }
}
