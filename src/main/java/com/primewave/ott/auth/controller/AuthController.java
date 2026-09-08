package com.primewave.ott.auth.controller;

import com.primewave.ott.auth.dto.*;
import com.primewave.ott.auth.service.AuthService;
import com.primewave.ott.common.response.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller exposing authentication-related endpoints under
 * {@code /api/auth}.
 * <p>
 * Delegates all business logic (validation of credentials, token
 * generation, persistence, etc.) to {@link AuthService}, and wraps
 * every response in the common {@link ApiResponse} envelope so
 * clients receive a consistent response shape across the API.
 * <p>
 * Uses Lombok's {@code @RequiredArgsConstructor} to generate a
 * constructor for the {@code final} {@link AuthService} dependency,
 * enabling constructor-based dependency injection.
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    /** Service layer handling registration, login, and token-refresh logic. */
    private final AuthService authService;

    /**
     * Registers a new user account.
     *
     * @param request registration details (validated via {@code @Valid})
     * @return {@code 201 Created} with an {@link AuthResponse} containing
     *         the newly created user's auth details (e.g. tokens), wrapped
     *         in a success {@link ApiResponse}
     */
    @PostMapping("/register")
    public ResponseEntity<ApiResponse<AuthResponse>> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = authService.register(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success("Registration successful", response));      
    }

    /**
     * Authenticates an existing user.
     *
     * @param request login credentials (validated via {@code @Valid})
     * @return {@code 200 OK} with an {@link AuthResponse} containing
     *         the issued auth tokens, wrapped in a success {@link ApiResponse}
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.success("Login successful", response));
    }

    /**
     * Issues a new access token (and possibly refresh token) given a
     * valid existing refresh token.
     *
     * @param request the refresh token payload (validated via {@code @Valid})
     * @return {@code 200 OK} with an {@link LoginResponse} containing
     *         the refreshed tokens, wrapped in a success {@link ApiResponse}
     */
    @PostMapping("/refresh")
    public ResponseEntity<ApiResponse<LoginResponse>> refresh(@Valid @RequestBody RefreshTokenRequest request) {
        LoginResponse response = authService.refresh(request);
        return ResponseEntity.ok(ApiResponse.success("Token refreshed", response));
    }
}