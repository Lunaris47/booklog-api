package com.jesse.booklog.controller;

import com.jesse.booklog.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for authentication endpoints.
 * Handles user registration and login requests.
 * All endpoints are publicly accessible (no token required).
 */
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    /** Service handling registration and login logic */
    private final AuthService authService;

    /**
     * Registers a new user account.
     * POST /api/auth/register
     *
     * @param body request body containing username, email, and password
     * @return 200 OK with success message, or 400 if validation fails
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody Map<String, String> body) {
        try {
            Map<String, String> response = authService.register(
                    body.get("username"),
                    body.get("email"),
                    body.get("password")
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Authenticates a user and returns a JWT token.
     * POST /api/auth/login
     *
     * @param body request body containing username and password
     * @return 200 OK with JWT token, or 400 if credentials are invalid
     */
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        try {
            Map<String, String> response = authService.login(
                    body.get("username"),
                    body.get("password")
            );
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}