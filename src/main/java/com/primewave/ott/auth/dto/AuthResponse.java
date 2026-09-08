package com.primewave.ott.auth.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response payload returned by authentication endpoints
 * ({@code /register}, {@code /login}, {@code /refresh}).
 * <p>
 * Carries the issued tokens along with basic identifying information
 * about the authenticated user, so clients can render user context
 * without needing a separate lookup call.
 * <p>
 * Lombok annotations used:
 * <ul>
 *   <li>{@code @Data} - generates getters/setters, {@code equals()},
 *       {@code hashCode()}, and {@code toString()}</li>
 *   <li>{@code @Builder} - enables fluent, builder-style construction</li>
 *   <li>{@code @NoArgsConstructor} / {@code @AllArgsConstructor} - generates
 *       both a no-args and an all-args constructor (useful for frameworks
 *       like Jackson that may need a default constructor, and for
 *       straightforward object creation elsewhere in the codebase)</li>
 * </ul>
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    /** JWT access token used to authenticate subsequent API requests. */
    //private String accessToken;

    /** JWT refresh token used to obtain a new access token once it expires. */
    //private String refreshToken;

    /** Type of the token, e.g. {@code "Bearer"}, for use in the Authorization header. */
    //private String tokenType;

    /** Unique identifier of the authenticated user. */
    //private Long userId;

    /** Email address of the authenticated user. */
    private String email;

    /** Display name of the authenticated user. */
    private String name;

    /** Role assigned to the user (e.g. {@code "USER"}, {@code "ADMIN"}), used for authorization. */
    //private String role;
}