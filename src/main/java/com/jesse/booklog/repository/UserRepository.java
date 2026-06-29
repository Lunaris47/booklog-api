package com.jesse.booklog.repository;

import com.jesse.booklog.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

/**
 * Repository interface for User entity.
 * Spring Data JPA automatically implements these methods at runtime.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    /** Find a user by their username */
    Optional<User> findByUsername(String username);

    /** Find a user by their email */
    Optional<User> findByEmail(String email);

    /** Check if a username is already taken */
    boolean existsByUsername(String username);

    /** Check if an email is already registered */
    boolean existsByEmail(String email);
}