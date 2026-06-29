package com.jesse.booklog.repository;

import com.jesse.booklog.entity.Book;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Book entity.
 * Spring Data JPA automatically implements these methods at runtime.
 */
@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /** Get all books belonging to a specific user */
    List<Book> findByUserId(Long userId);

    /** Get all books for a user filtered by status */
    List<Book> findByUserIdAndStatus(Long userId, String status);

    /** Find a specific book by id, but only if it belongs to the given user */
    Optional<Book> findByIdAndUserId(Long id, Long userId);

    /** Search books by title containing a keyword (case-insensitive) */
    List<Book> findByUserIdAndTitleContainingIgnoreCase(Long userId, String title);

    /** Count books by status for a specific user (used for stats) */
    long countByUserIdAndStatus(Long userId, String status);
}