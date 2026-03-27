package com.dibimbing.ticketing_api.service;

import com.dibimbing.ticketing_api.dto.auth.AuthResponse;
import com.dibimbing.ticketing_api.dto.auth.LoginRequest;
import com.dibimbing.ticketing_api.dto.auth.RegisterRequest;
import com.dibimbing.ticketing_api.entity.Role;
import com.dibimbing.ticketing_api.entity.User;
import com.dibimbing.ticketing_api.entity.enums.RoleName;
import com.dibimbing.ticketing_api.exception.BadRequestException;
import com.dibimbing.ticketing_api.repository.RoleRepository;
import com.dibimbing.ticketing_api.repository.UserRepository;
import com.dibimbing.ticketing_api.security.CustomUserDetails;
import com.dibimbing.ticketing_api.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already registered");
        }

        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new BadRequestException("Default USER role not found"));

        User user = new User();
        user.setFullName(request.getFullName());
        user.setEmail(request.getEmail().toLowerCase());
        user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        user.setRoles(Set.of(userRole));

        User savedUser = userRepository.save(user);
        CustomUserDetails userDetails = new CustomUserDetails(savedUser);
        String token = jwtService.generateToken(userDetails, Map.of("roles", userDetails.getAuthorities()));
        return buildAuthResponse(savedUser, token);
    }

    public AuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail().toLowerCase(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();
        User user = userRepository.findByEmail(userDetails.getUsername())
                .orElseThrow(() -> new BadRequestException("User not found"));
        String token = jwtService.generateToken(userDetails, Map.of("roles", userDetails.getAuthorities()));
        return buildAuthResponse(user, token);
    }

    private AuthResponse buildAuthResponse(User user, String token) {
        String role = user.getRoles().stream().findFirst().map(r -> r.getName().name()).orElse("USER");
        return AuthResponse.builder()
                .token(token)
                .tokenType("Bearer")
                .userId(user.getId())
                .fullName(user.getFullName())
                .email(user.getEmail())
                .role(role)
                .build();
    }
}
