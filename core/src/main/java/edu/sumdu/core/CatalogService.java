package edu.sumdu.core;

import java.time.*;
import java.util.*;

import org.springframework.stereotype.Service;
import org.springframework.security.access.prepost.PreAuthorize;

@Service
@org.springframework.transaction.annotation.Transactional
public class CatalogService {
    private final CatalogRepositoryPort books;
    private final CommentRepositoryPort reviews;
    private final Clock clock;

    public CatalogService(CatalogRepositoryPort books, CommentRepositoryPort reviews, Clock clock) {
        this.books = books;
        this.reviews = reviews;
        this.clock = clock;
    }

    public Page<Book> search(String query, PageRequest request) {
        if (query.length() > 200) throw new IllegalArgumentException("Query too long");
        return books.search(query.strip(), request);
    }

    public Book book(long id) {
        if (id < 1) throw new IllegalArgumentException("Invalid book id");
        return books.findBook(id).orElseThrow(() -> new NoSuchElementException("Book not found"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Book save(Book b) {
        if (b.id() < 0 || b.year() < 1 || b.year() > Year.now(clock).getValue())
            throw new IllegalArgumentException("Invalid book");
        if (b.id() != 0) book(b.id());
        return books.save(new Book(b.id(), required(b.title(), 160), required(b.author(), 100), b.year()));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void remove(long id) {
        book(id);
        if (!books.remove(id)) throw new NoSuchElementException();
    }

    public List<Comment> comments(long bookId) {
        book(bookId);
        return reviews.comments(bookId);
    }

    public List<Comment> getCommentsByUser(long id) {
        return reviews.findByUserId(id);
    }

    private String required(String value, int max) {
        if (value == null || value.isBlank() || value.strip().length() > max)
            throw new IllegalArgumentException("Expected nonblank field of length 1.." + max);
        return value.strip();
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Comment add(long bookId, String author, String text) {
        book(bookId);
        return reviews.add(bookId, required(author, 80), required(text, 2000), clock.instant());
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void delete(long bookId, long id) {
        Comment comment = reviews.findComment(id).filter(c -> c.bookId() == bookId)
                .orElseThrow(() -> new NoSuchElementException("Comment not found"));
        Instant deadline = comment.createdAt().plus(Duration.ofHours(24));
        if (!clock.instant().isBefore(deadline))
            throw new ExpiredCommentException();
        if (!reviews.delete(bookId, id)) throw new NoSuchElementException("Comment not found");
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void editComment(long bookId, long commentId, String text) {
        reviews.findComment(commentId).filter(c -> c.bookId() == bookId).orElseThrow();
        reviews.updateText(commentId, required(text, 2000));
    }

    public static class ExpiredCommentException extends RuntimeException {
        public ExpiredCommentException() {
            super("Deletion period expired");
        }
    }
}
