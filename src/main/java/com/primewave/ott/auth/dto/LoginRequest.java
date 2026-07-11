package com.primewave.ott.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

/** Request payload for the {@code /login} endpoint. */
@Data
public class LoginRequest {

    /** User's email address; must be non-blank and a valid email format. */
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    /** User's password; must be non-blank. */
    @NotBlank(message = "Password is required")
    private String password;
}