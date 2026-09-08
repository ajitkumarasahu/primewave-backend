package com.primewave.ott.auth.service;

import com.primewave.ott.auth.dto.*;                                   // Request/response DTOs (RegisterRequest, LoginRequest, RefreshTokenRequest, AuthResponse)
import com.primewave.ott.common.exception.BadRequestException;         // Custom exception for invalid client input / auth failures
import com.primewave.ott.user.entity.Role;                             // Enum of user roles (e.g. VIEWER, ADMIN)
import com.primewave.ott.user.entity.User;                             // User JPA entity
import com.primewave.ott.user.entity.UserStatus;                       // Enum of account statuses (e.g. ACTIVE, SUSPENDED)
import com.primewave.ott.user.repository.UserRepository;               // Spring Data repository for User persistence/lookup
import lombok.RequiredArgsConstructor;                                 // Generates constructor for final fields (DI)
import org.springframework.security.authentication.AuthenticationManager;          // Spring Security entry point that runs the authentication process
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken; // Auth token carrying email/password for AuthenticationManager to verify
//import org.springframework.security.core.userdetails.UserDetails;      // Imported but unused in this class's current logic
import org.springframework.security.crypto.password.PasswordEncoder;   // Encodes/verifies password hashes (e.g. BCrypt)
import org.springframework.stereotype.Service;                         // Marks this class as a Spring-managed service bean

/** Business logic for registration, login, and token refresh. */
@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Registers a new user: rejects duplicate emails, hashes the password,
     * persists the user as an active VIEWER, then issues tokens.
     */
    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email is already registered");
        }

        User user = User.builder()
            .name(request.getName())
            .email(request.getEmail())
            .passwordHash(passwordEncoder.encode(request.getPassword()))
            .role(Role.VIEWER)
            .status(UserStatus.ACTIVE)
            .build();

        User saved = userRepository.save(user);

        // String accessToken = jwtService.generateAccessToken(saved);
        // String refreshToken = jwtService.generateRefreshToken(saved);
        // return buildAuthResponse(saved, accessToken, refreshToken);
        return buildAuthResponse(saved, null, null);
    }

    /**
     * Authenticates credentials via Spring Security's AuthenticationManager,
     * then looks up the user and issues fresh tokens.
     */
    public LoginResponse login(LoginRequest request) {
        authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
            .orElseThrow(() -> new BadRequestException("Invalid email or password"));

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        return LoginResponse.builder()
            .accessToken(accessToken)
            .refreshToken(refreshToken)
            .tokenType("Bearer")
        .build();
    }

    /**
     * Validates a refresh token and, if valid, issues a new access/refresh
     * token pair for the associated user.
     */
    public LoginResponse refresh(RefreshTokenRequest request) {
        String email = jwtService.extractEmail(request.getRefreshToken());

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new BadRequestException("Invalid refresh token"));

        if (!jwtService.isTokenValid(request.getRefreshToken(), user)) {
            throw new BadRequestException("Refresh token is invalid or expired");
        }

        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);

        return LoginResponse.builder()
            .accessToken(newAccessToken)
            .refreshToken(newRefreshToken)
            .tokenType("Bearer")
        .build();
    }

    /** Assembles the standard auth response payload for a given user and token pair. */
    private AuthResponse buildAuthResponse(User user, String accessToken, String refreshToken) {
        return AuthResponse.builder()
            .email(user.getEmail())
            .name(user.getName())
        .build();
    }
}