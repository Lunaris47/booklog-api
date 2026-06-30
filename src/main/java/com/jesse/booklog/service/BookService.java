package com.jesse.booklog.service;

import com.jesse.booklog.entity.Book;
import com.jesse.booklog.entity.User;
import com.jesse.booklog.repository.BookRepository;
import com.jesse.booklog.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Service class handling all book-related business logic.
 * Ensures users can only access and modify their own books.
 */
@Service
@RequiredArgsConstructor
public class BookService {

    /** Repository for book database operations */
    private final BookRepository bookRepository;

    /** Repository for looking up the authenticated user */
    private final UserRepository userRepository;

    /**
     * Retrieves all books for the authenticated user.
     * Optionally filters by status if provided.
     *
     * @param username  the authenticated user's username
     * @param status    optional status filter (to-read, reading, completed)
     * @return list of books belonging to the user
     */
    public List<Book> getBooks(String username, String status) {
        User user = getUser(username);
        if (status != null && !status.isEmpty()) {
            return bookRepository.findByUserIdAndStatus(user.getId(), status);
        }
        return bookRepository.findByUserId(user.getId());
    }

    /**
     * Searches books by title keyword for the authenticated user.
     *
     * @param username the authenticated user's username
     * @param query    the search keyword
     * @return list of books whose titles contain the keyword
     */
    public List<Book> searchBooks(String username, String query) {
        User user = getUser(username);
        return bookRepository.findByUserIdAndTitleContainingIgnoreCase(
                user.getId(), query
        );
    }

    /**
     * Adds a new book to the authenticated user's library.
     *
     * @param username  the authenticated user's username
     * @param body      map containing book fields (title, author, genre, series, status, rating, coverUrl)
     * @return the newly created Book entity
     */
    public Book addBook(String username, Map<String, String> body) {
        User user = getUser(username);

        // Validate rating against status
        String status = body.getOrDefault("status", "to-read");
        int rating = Integer.parseInt(body.getOrDefault("rating", "0"));

        if (rating > 0 && status.equals("to-read")) {
            throw new RuntimeException("Cannot rate a book you haven't started reading.");
        }

        Book book = new Book();
        book.setUser(user);
        book.setTitle(body.get("title"));
        book.setAuthor(body.getOrDefault("author", "Unknown"));
        book.setGenre(body.getOrDefault("genre", null));
        book.setSeries(body.getOrDefault("series", null));
        book.setStatus(status);
        book.setRating(rating);
        book.setCoverUrl(body.getOrDefault("coverUrl", null));

        return bookRepository.save(book);
    }

    /**
     * Updates an existing book in the authenticated user's library.
     * Only updates fields that are present in the request body.
     *
     * @param username  the authenticated user's username
     * @param bookId    the ID of the book to update
     * @param body      map containing fields to update
     * @return the updated Book entity
     */
    public Book updateBook(String username, Long bookId, Map<String, String> body) {
        User user = getUser(username);

        // Ensure the book belongs to this user
        Book book = bookRepository.findByIdAndUserId(bookId, user.getId())
                .orElseThrow(() -> new RuntimeException("Book not found."));

        // Update only fields that are provided
        if (body.containsKey("title")) book.setTitle(body.get("title"));
        if (body.containsKey("author")) book.setAuthor(body.get("author"));
        if (body.containsKey("genre")) book.setGenre(body.get("genre"));
        if (body.containsKey("series")) book.setSeries(body.get("series"));
        if (body.containsKey("coverUrl")) book.setCoverUrl(body.get("coverUrl"));

        if (body.containsKey("status")) {
            String newStatus = body.get("status");
            book.setStatus(newStatus);

            // Reset rating if status changed back to to-read
            if (newStatus.equals("to-read")) {
                book.setRating(0);
            }
        }

        if (body.containsKey("rating")) {
            int rating = Integer.parseInt(body.get("rating"));
            if (rating > 0 && book.getStatus().equals("to-read")) {
                throw new RuntimeException("Cannot rate a book you haven't started reading.");
            }
            book.setRating(rating);
        }

        return bookRepository.save(book);
    }

    /**
     * Deletes a book from the authenticated user's library.
     *
     * @param username  the authenticated user's username
     * @param bookId    the ID of the book to delete
     * @return map containing a success message
     */
    public Map<String, String> deleteBook(String username, Long bookId) {
        User user = getUser(username);

        // Ensure the book belongs to this user
        Book book = bookRepository.findByIdAndUserId(bookId, user.getId())
                .orElseThrow(() -> new RuntimeException("Book not found."));

        bookRepository.delete(book);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Book deleted successfully.");
        return response;
    }

    /**
     * Returns reading statistics for the authenticated user.
     * Includes counts by status.
     *
     * @param username the authenticated user's username
     * @return map containing stats (toRead, reading, completed, total)
     */
    public Map<String, Long> getStats(String username) {
        User user = getUser(username);
        Long id = user.getId();

        Map<String, Long> stats = new HashMap<>();
        stats.put("toRead", bookRepository.countByUserIdAndStatus(id, "to-read"));
        stats.put("reading", bookRepository.countByUserIdAndStatus(id, "reading"));
        stats.put("completed", bookRepository.countByUserIdAndStatus(id, "completed"));
        stats.put("total", bookRepository.countByUserIdAndStatus(id, "to-read")
                + bookRepository.countByUserIdAndStatus(id, "reading")
                + bookRepository.countByUserIdAndStatus(id, "completed"));

        return stats;
    }

    /**
     * Helper method to look up a user by username.
     * Throws an exception if the user is not found.
     */
    private User getUser(String username) {
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found."));
    }
}