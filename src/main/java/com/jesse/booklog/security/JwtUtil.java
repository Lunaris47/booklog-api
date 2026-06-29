package com.jesse.booklog.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HexFormat;

/**
 * Utility class for generating, parsing, and validating JWT tokens.
 * Tokens are signed with a secure 256-bit secret key.
 */
@Component
public class JwtUtil {

    /** Secret key loaded from application.properties */
    @Value("${jwt.secret}")
    private String secret;

    /** Token expiration time in milliseconds (default: 24 hours) */
    @Value("${jwt.expiration}")
    private long expiration;

    /**
     * Builds the signing key from the hex-encoded secret string.
     */
    private SecretKey getSigningKey() {
        byte[] keyBytes = HexFormat.of().parseHex(secret);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    /**
     * Generates a JWT token for the given username.
     * @param username the authenticated user's username
     * @return signed JWT token string
     */
    public String generateToken(String username) {
        return Jwts.builder()
                .subject(username)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    /**
     * Extracts the username from a JWT token.
     * @param token the JWT token string
     * @return the username stored in the token
     */
    public String extractUsername(String token) {
        return extractClaims(token).getSubject();
    }

    /**
     * Validates a JWT token against the given username.
     * @param token the JWT token string
     * @param username the expected username
     * @return true if the token is valid and not expired
     */
    public boolean validateToken(String token, String username) {
        return extractUsername(token).equals(username) && !isTokenExpired(token);
    }

    /**
     * Checks if a JWT token has expired.
     */
    private boolean isTokenExpired(String token) {
        return extractClaims(token).getExpiration().before(new Date());
    }

    /**
     * Parses and returns the claims body from a JWT token.
     */
    private Claims extractClaims(String token) {
        return Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}