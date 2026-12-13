package edu.sumdu.persistence;

import edu.sumdu.core.*;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import java.util.*;
import java.time.Instant;

@Repository
@Transactional
public class JpaCatalogAdapter implements CatalogRepositoryPort, CommentRepositoryPort, UserPort {
    private final BookRepository books;
    private final UserRepository users;
    private final CommentRepository comments;

    public JpaCatalogAdapter(BookRepository books, UserRepository users, CommentRepository comments) {
        this.books = books;
        this.users = users;
        this.comments = comments;
    }

    private Book book(BookEntity e) {
        return new Book(e.id, e.title, e.author, e.year);
    }

    public Page<Book> search(String query, PageRequest request) {
        String q = query.toLowerCase(Locale.ROOT);
        Comparator<Book> order = switch (request.sort().replace("-", "")) {
            case "author" -> Comparator.comparing(Book::author);
            case "title" -> Comparator.comparing(Book::title);
            default -> Comparator.comparingLong(Book::id);
        };
        if (request.sort().startsWith("-")) order = order.reversed();
        var list = books.findAll().stream().map(this::book)
                .filter(b -> (b.title() + " " + b.author()).toLowerCase(Locale.ROOT).contains(q))
                .sorted(order.thenComparingLong(Book::id)).toList();
        return new Page<>(list.stream().skip(request.offset()).limit(request.size()).toList(),
                request.page(), request.size(), list.size());
    }

    public Optional<Book> findBook(long id) {
        return books.findById(id).map(this::book);
    }

    public Book save(Book b) {
        BookEntity entity = b.id() == 0 ? new BookEntity() : books.findById(b.id()).orElseThrow();
        entity.title = b.title();
        entity.author = b.author();
        entity.year = b.year();
        return book(books.save(entity));
    }

    public boolean remove(long id) {
        return books.findById(id).map(b -> { books.delete(b); return true; }).orElse(false);
    }

    private Comment comment(CommentEntity c) {
        return new Comment(c.id, c.book.id, c.user.username, c.body, c.createdAt, c.user.id, c.book.title);
    }

    public List<Comment> comments(long bookId) {
        return comments.findByBookIdOrderByCreatedAtDesc(bookId).stream().map(this::comment).toList();
    }

    public List<Comment> findByUserId(long id) {
        return comments.findByUserId(id).stream().map(this::comment)
                .sorted(Comparator.comparing(Comment::createdAt).reversed()).toList();
    }

    public Optional<Comment> findComment(long id) {
        return comments.findById(id).map(this::comment);
    }

    public Comment add(long bookId, String author, String text, Instant time) {
        var c = new CommentEntity();
        c.book = books.findById(bookId).orElseThrow();
        c.user = users.findByUsername(author).orElseThrow();
        c.body = text;
        c.createdAt = time;
        return comment(comments.save(c));
    }

    public void updateText(long id, String text) {
        var row = comments.findById(id).orElseThrow();
        row.body = text;
        comments.save(row);
    }

    public boolean delete(long bookId, long id) {
        var current = comments.findById(id).filter(c -> c.book.id == bookId);
        current.ifPresent(comments::delete);
        return current.isPresent();
    }

    private User user(UserEntity u) {
        return new User(u.id, u.username, u.password, u.role, u.enabled);
    }

    public Optional<User> byId(long id) { return users.findById(id).map(this::user); }
    public Optional<User> byName(String name) { return users.findByUsername(name).map(this::user); }

    public void register(String name, String hash, String code) {
        var u = new UserEntity();
        u.username = name;
        u.password = hash;
        u.role = "USER";
        u.enabled = code == null;
        u.confirmation = code;
        users.save(u);
    }

    public boolean confirm(String code) {
        return users.findByConfirmation(code).map(u -> {
            u.enabled = true;
            u.confirmation = null;
            return true;
        }).orElse(false);
    }
}
