package com.project.platform.security;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.project.platform.entity.User;
import com.project.platform.repository.UserRoleRepository;
import com.project.platform.service.UserService;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserService userService;
    private final UserRoleRepository userRoleRepository;

    public CustomUserDetailsService(
            UserService userService,
            UserRoleRepository userRoleRepository) {
        this.userService = userService;
        this.userRoleRepository = userRoleRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userService.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException("User not found: " + email));

        String[] authorities = userRoleRepository
                .findByUserId(user.getId())
                .stream()
                .map(userRole -> "ROLE_" + userRole.getRole().getName())
                .toArray(String[]::new);

        return org.springframework.security.core.userdetails.User
                .withUsername(user.getEmail())
                .password(user.getPasswordHash())
                .authorities(authorities)
                .disabled(!Boolean.TRUE.equals(user.getEnabled()))
                .build();
    }
}