package com.dibimbing.ticketing_api.controller;

import com.dibimbing.ticketing_api.constant.ApiPath;
import com.dibimbing.ticketing_api.dto.auth.AuthResponse;
import com.dibimbing.ticketing_api.dto.auth.LoginRequest;
import com.dibimbing.ticketing_api.dto.auth.RegisterRequest;
import com.dibimbing.ticketing_api.dto.common.ApiResponse;
import com.dibimbing.ticketing_api.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiPath.AUTH)
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.ok(ApiResponse.<AuthResponse>builder()
                .message("Register success")
                .data(authService.register(request))
                .build());
    }

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<AuthResponse>> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(ApiResponse.<AuthResponse>builder()
                .message("Login success")
                .data(authService.login(request))
                .build());
    }
}
