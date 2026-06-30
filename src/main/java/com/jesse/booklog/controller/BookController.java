package com.jesse.booklog.controller;

import com.jesse.booklog.entity.Book;
import com.jesse.booklog.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;

/**
 * REST controller for all book-related endpoints.
 * All endpoints require a valid JWT token.
 * The authenticated user's username is extracted automatically
 * from the JWT token via the Principal object.
 */
@RestController
@RequestMapping("/api/books")
@RequiredArgsConstructor
public class BookController {

    /** Service handling all book business logic */
    private final BookService bookService;

    /**
     * Gets all books for the authenticated user.
     * Optionally filters by status using a query parameter.
     * GET /api/books
     * GET /api/books?status=reading
     *
     * @param principal the authenticated user (injected by Spring Security)
     * @param status    optional status filter
     * @return list of the user's books
     */
    @GetMapping
    public ResponseEntity<List<Book>> getBooks(
            Principal principal,
            @RequestParam(required = false) String status) {
        try {
            List<Book> books = bookService.getBooks(principal.getName(), status);
            return ResponseEntity.ok(books);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Searches the authenticated user's books by title keyword.
     * GET /api/books/search?query=dune
     *
     * @param principal the authenticated user
     * @param query     the search keyword to match against book titles
     * @return list of matching books
     */
    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooks(
            Principal principal,
            @RequestParam String query) {
        try {
            List<Book> books = bookService.searchBooks(principal.getName(), query);
            return ResponseEntity.ok(books);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }

    /**
     * Adds a new book to the authenticated user's library.
     * POST /api/books
     *
     * @param principal the authenticated user
     * @param body      request body containing book fields
     * @return the newly created book
     */
    @PostMapping
    public ResponseEntity<?> addBook(
            Principal principal,
            @RequestBody Map<String, String> body) {
        try {
            Book book = bookService.addBook(principal.getName(), body);
            return ResponseEntity.ok(book);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Updates an existing book in the authenticated user's library.
     * PUT /api/books/{id}
     *
     * @param principal the authenticated user
     * @param id        the ID of the book to update
     * @param body      request body containing fields to update
     * @return the updated book
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateBook(
            Principal principal,
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            Book book = bookService.updateBook(principal.getName(), id, body);
            return ResponseEntity.ok(book);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Deletes a book from the authenticated user's library.
     * DELETE /api/books/{id}
     *
     * @param principal the authenticated user
     * @param id        the ID of the book to delete
     * @return success message
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteBook(
            Principal principal,
            @PathVariable Long id) {
        try {
            Map<String, String> response = bookService.deleteBook(principal.getName(), id);
            return ResponseEntity.ok(response);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Returns reading statistics for the authenticated user.
     * GET /api/books/stats
     *
     * @param principal the authenticated user
     * @return map containing book counts by status
     */
    @GetMapping("/stats")
    public ResponseEntity<Map<String, Long>> getStats(Principal principal) {
        try {
            Map<String, Long> stats = bookService.getStats(principal.getName());
            return ResponseEntity.ok(stats);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().build();
        }
    }
}