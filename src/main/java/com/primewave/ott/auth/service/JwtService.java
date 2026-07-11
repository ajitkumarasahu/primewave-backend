package com.primewave.ott.auth.service;

import io.jsonwebtoken.Claims;                                     // JWT payload/claims interface (subject, expiration, custom claims)
import io.jsonwebtoken.ExpiredJwtException;                        // Thrown by jjwt when parsing an expired token
import io.jsonwebtoken.Jwts;                                       // Entry point for building and parsing JWTs
import io.jsonwebtoken.security.Keys;                              // Helper for constructing signing keys (e.g. HMAC-SHA)
import org.springframework.beans.factory.annotation.Value;         // Injects values from application properties (jwt.secret, expirations)
import org.springframework.security.core.userdetails.UserDetails;  // Spring Security's user representation, used as token subject source
import org.springframework.stereotype.Service;                     // Marks this class as a Spring-managed service bean

import javax.crypto.SecretKey;                                     // Key type used for HMAC signing/verification
import java.nio.charset.StandardCharsets;                          // Charset used to convert the secret string to bytes
import java.util.Date;                                             // Used for issuedAt/expiration timestamps
import java.util.HashMap;                                          // Mutable map implementation for building claims
import java.util.Map;                                              // Claims map type
import java.util.function.Function;                                // Generic functional interface for claim extraction

/** Issues and validates JWT access/refresh tokens. */
@Service
public class JwtService {

    /** Secret used to sign/verify tokens, loaded from application properties. */
    @Value("${jwt.secret}")
    private String secretKey;

    /** Access token lifetime in milliseconds. */
    @Value("${jwt.access-token-expiration-ms}")
    private long accessTokenExpirationMs;

    /** Refresh token lifetime in milliseconds. */
    @Value("${jwt.refresh-token-expiration-ms}")
    private long refreshTokenExpirationMs;

    /** Builds the HMAC signing key from the configured secret. */
    private SecretKey getSigningKey() {
        return Keys.hmacShaKeyFor(secretKey.getBytes(StandardCharsets.UTF_8));
    }

    /** Generates an access token embedding the user's authorities as a claim. */
    public String generateAccessToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("authorities", userDetails.getAuthorities());
        return buildToken(claims, userDetails.getUsername(), accessTokenExpirationMs);
    }

    /** Generates a refresh token with no extra claims beyond subject/timestamps. */
    public String generateRefreshToken(UserDetails userDetails) {
        return buildToken(new HashMap<>(), userDetails.getUsername(), refreshTokenExpirationMs);
    }

    /** Builds and signs a JWT with the given claims, subject, and expiration window. */
    private String buildToken(Map<String, Object> claims, String subject, long expirationMs) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expirationMs);

        return Jwts.builder()
            .claims(claims)
            .subject(subject)
            .issuedAt(now)
            .expiration(expiry)
            .signWith(getSigningKey())
            .compact();
    }

    /** Extracts the email (stored as the token subject) from a token. */
    public String extractEmail(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    /** Generic claim extraction helper, given a resolver function. */
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    /** Parses and verifies the token's signature, returning all claims. */
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /** Checks the token's subject matches the given user and that it isn't expired. */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        try {
            final String email = extractEmail(token);
            return email.equals(userDetails.getUsername()) && !isTokenExpired(token);
        } catch (ExpiredJwtException e) {
            return false;
        }
    }

    /** Checks whether the token's expiration claim is in the past. */
    private boolean isTokenExpired(String token) {
        return extractClaim(token, Claims::getExpiration).before(new Date());
    }
}