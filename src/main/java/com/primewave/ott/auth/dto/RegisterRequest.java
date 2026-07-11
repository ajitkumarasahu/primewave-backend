package com.primewave.ott.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Request payload for the {@code /register} endpoint. */
@Data
public class RegisterRequest {

    /** Display name of the new user; must be non-blank. */
    @NotBlank(message = "Name is required")
    private String name;

    /** Email address of the new user; must be non-blank and a valid email format. */
    @NotBlank(message = "Email is required")
    @Email(message = "Email must be valid")
    private String email;

    /** Password for the new account; must be non-blank and at least 8 characters. */
    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must be at least 8 characters")
    private String password;
}