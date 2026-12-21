package com.project.platform.service;

import java.util.List;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.dto.AuthResponse;
import com.project.platform.dto.LoginRequest;
import com.project.platform.entity.User;
import com.project.platform.entity.UserRole;
import com.project.platform.repository.UserRepository;
import com.project.platform.repository.UserRoleRepository;
import com.project.platform.security.JwtService;

@Service
public class LoginService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final UserRoleRepository userRoleRepository;
    private final JwtService jwtService;

    public LoginService(
            AuthenticationManager authenticationManager,
            UserRepository userRepository,
            UserRoleRepository userRoleRepository,
            JwtService jwtService) {

        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.userRoleRepository = userRoleRepository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {

        String email = request.getEmail().trim().toLowerCase();

        Authentication authentication =
                authenticationManager.authenticate(
                        new UsernamePasswordAuthenticationToken(
                                email,
                                request.getPassword()));

        if (!authentication.isAuthenticated()) {
            throw new IllegalArgumentException("Invalid login credentials.");
        }

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new IllegalArgumentException("User not found."));

        List<UserRole> userRoles =
                userRoleRepository.findByUserId(user.getId());

        if (userRoles.isEmpty()) {
            throw new IllegalStateException(
                    "No role assigned to this account.");
        }

        String role = userRoles.get(0).getRole().getName();

        String token = jwtService.generateToken(email);

        return new AuthResponse(
        token,
        user.getId(),
        user.getFullName(),
        user.getEmail(),
        role
);
    }
}