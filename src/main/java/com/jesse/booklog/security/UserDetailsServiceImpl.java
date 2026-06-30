package com.jesse.booklog.security;

import com.jesse.booklog.entity.User;
import com.jesse.booklog.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

/**
 * Implementation of Spring Security's UserDetailsService.
 * Tells Spring Security how to load a user from our database
 * by username during authentication.
 */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    /** Repository for looking up users in the database */
    private final UserRepository userRepository;

    /**
     * Loads a user by username for Spring Security authentication.
     * Called automatically by the JwtFilter on each protected request.
     *
     * @param username the username to look up
     * @return UserDetails object containing the user's credentials
     * @throws UsernameNotFoundException if no user exists with that username
     */
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        // Look up the user in the database
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "User not found with username: " + username
                ));

        // Return a Spring Security UserDetails object
        // Empty authorities list since we're not using roles yet
        return new org.springframework.security.core.userdetails.User(
                user.getUsername(),
                user.getPassword(),
                new ArrayList<>()
        );
    }
}