package com.primewave.ott.auth.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Request payload for the {@code /refresh} endpoint. */
@Data
public class RefreshTokenRequest {

    /** Refresh token previously issued to the user; must be non-blank. */
    @NotBlank(message = "Refresh token is required")
    private String refreshToken;
}