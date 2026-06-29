package com.jesse.booklog.service;

import com.jesse.booklog.entity.User;
import com.jesse.booklog.repository.UserRepository;
import com.jesse.booklog.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Service class handling user registration and login logic.
 * Passwords are hashed before storage and JWT tokens are
 * issued upon successful authentication.
 */
@Service
@RequiredArgsConstructor
public class AuthService {

    /** Repository for user database operations */
    private final UserRepository userRepository;

    /** Utility class for generating and validating JWT tokens */
    private final JwtUtil jwtUtil;

    /** Spring Security password encoder for hashing passwords */
    private final PasswordEncoder passwordEncoder;

    /**
     * Registers a new user account.
     * Validates that the username and email are not already taken,
     * hashes the password, and saves the user to the database.
     *
     * @param username desired username
     * @param email    user's email address
     * @param password plain text password (will be hashed)
     * @return map containing a success message
     * @throws RuntimeException if username or email already exists
     */
    public Map<String, String> register(String username, String email, String password) {

        // Check if username is already taken
        if (userRepository.existsByUsername(username)) {
            throw new RuntimeException("Username is already taken.");
        }

        // Check if email is already registered
        if (userRepository.existsByEmail(email)) {
            throw new RuntimeException("Email is already registered.");
        }

        // Build and save the new user
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));

        userRepository.save(user);

        Map<String, String> response = new HashMap<>();
        response.put("message", "User registered successfully.");
        return response;
    }

    /**
     * Authenticates a user and returns a JWT token.
     * Looks up the user by username, verifies the password,
     * and generates a signed JWT token on success.
     *
     * @param username the user's username
     * @param password the plain text password to verify
     * @return map containing the JWT token
     * @throws RuntimeException if credentials are invalid
     */
    public Map<String, String> login(String username, String password) {

        // Look up the user by username
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("Invalid username or password."));

        // Verify the password against the stored hash
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("Invalid username or password.");
        }

        // Generate and return JWT token
        String token = jwtUtil.generateToken(username);

        Map<String, String> response = new HashMap<>();
        response.put("token", token);
        return response;
    }
}