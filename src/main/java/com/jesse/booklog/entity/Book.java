package com.jesse.booklog.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * Represents a book in a user's library.
 * Maps to the "books" table in the database.
 */
@Data
@Entity
@Table(name = "books")
public class Book {

    /** Auto-incremented primary key */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * The user who owns this book.
     * Excluded from API responses to avoid exposing user data.
     */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    /** Title of the book — required */
    @Column(nullable = false)
    private String title;

    /** Author of the book */
    @Column
    private String author;

    /** Genre of the book */
    @Column
    private String genre;

    /** Series the book belongs to, if any */
    @Column
    private String series;

    /**
     * Reading status of the book.
     * Allowed values: "to-read", "reading", "completed"
     */
    @Column(nullable = false)
    private String status;

    /**
     * Star rating from 0 to 5.
     * Allowed for "reading" and "completed" books only.
     */
    @Column
    private int rating;

    /** URL to the book's cover image from Open Library */
    @Column(name = "cover_url")
    private String coverUrl;

    /** Timestamp of when the book was added */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /** Timestamp of when the book was last updated */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /** Automatically sets createdAt before first save */
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    /** Automatically updates updatedAt on every save */
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}