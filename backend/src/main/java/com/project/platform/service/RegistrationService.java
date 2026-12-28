package com.project.platform.service;

import java.util.Locale;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.dto.RegisterRequest;
import com.project.platform.dto.UserResponse;
import com.project.platform.entity.Role;
import com.project.platform.entity.User;
import com.project.platform.entity.UserRole;
import com.project.platform.mapper.EntityMapper;
import com.project.platform.repository.RoleRepository;
import com.project.platform.repository.UserRepository;
import com.project.platform.repository.UserRoleRepository;
import com.project.platform.exception.DuplicateResourceException;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final UserRoleRepository userRoleRepository;
    private final PasswordEncoder passwordEncoder;
    private final EntityMapper entityMapper;
    private final NotificationService notificationService;

    public RegistrationService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            UserRoleRepository userRoleRepository,
            PasswordEncoder passwordEncoder,
            EntityMapper entityMapper,
            NotificationService notificationService) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.userRoleRepository = userRoleRepository;
        this.passwordEncoder = passwordEncoder;
        this.entityMapper = entityMapper;
        this.notificationService = notificationService;
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {

        String email = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        if (userRepository.existsByEmail(email)) {
            throw new DuplicateResourceException(
                "An account with this email already exists.");
        }

        String roleName = request.getRole()
                .trim()
                .toUpperCase(Locale.ROOT);

        if (!roleName.equals("GOVERNMENT")
                && !roleName.equals("STARTUP")) {
            throw new IllegalArgumentException(
                    "Only GOVERNMENT and STARTUP registration is allowed.");
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Requested role does not exist."));

        User user = new User();
        user.setFullName(request.getFullName().trim());
        user.setEmail(email);
        user.setPasswordHash(
                passwordEncoder.encode(request.getPassword()));
        user.setEnabled(true);

        User savedUser = userRepository.save(user);

        UserRole userRole = new UserRole(savedUser, role);
        userRoleRepository.save(userRole);

        String title = roleName.equals("STARTUP")
                ? "New startup registration"
                : "New government officer registration";

        String message = savedUser.getFullName()
                + " (" + email + ") registered a new "
                + roleName.toLowerCase(Locale.ROOT) + " account.";

        userRoleRepository.findByRole_NameAndUser_EnabledTrue("ADMIN")
                .forEach(adminRole -> notificationService.createNotification(
                        adminRole.getUser().getId(),
                        title,
                        message,
                        "REGISTRATION",
                        "USER",
                        savedUser.getId()
                ));

        return entityMapper.toUserResponse(savedUser, roleName);
    }
}