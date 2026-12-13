package edu.sumdu.web;

import edu.sumdu.core.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.net.URI;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping(value = "/api/books", produces = "application/json;charset=UTF-8")
public class BookController {
    private final CatalogService service;

    public BookController(CatalogService service) {
        this.service = service;
    }

    public record Input(String author, String text) {}

    @PostMapping
    public ResponseEntity<Book> create(@RequestBody Book b) {
        Book saved = service.save(new Book(0, b.title(), b.author(), b.year()));
        return ResponseEntity.created(URI.create("/books/" + saved.id())).body(saved);
    }

    @PutMapping("/{id}")
    public Book change(@PathVariable long id, @RequestBody Book b) {
        service.book(id);
        return service.save(new Book(id, b.title(), b.author(), b.year()));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> remove(@PathVariable long id) {
        service.remove(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public Page<Book> search(@RequestParam(defaultValue = "") String q,
                             @RequestParam(defaultValue = "1") int page,
                             @RequestParam(defaultValue = "${catalog.page-size}") int size,
                             @RequestParam(defaultValue = "title") String sort) {
        return service.search(q, new PageRequest(page, size, sort));
    }

    @GetMapping("/{id}")
    public Map<String, Object> book(@PathVariable long id) {
        return Map.of("book", service.book(id), "comments", service.comments(id));
    }

    @GetMapping("/{id}/comments")
    public List<Comment> comments(@PathVariable long id) {
        return service.comments(id);
    }

    @PostMapping("/{id}/comments")
    public ResponseEntity<Comment> add(@PathVariable long id, @RequestBody Input input) {
        Comment created = service.add(id, org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName(), input.text());
        return ResponseEntity.created(URI.create("/books/" + id + "/comments/" + created.id())).body(created);
    }

    @DeleteMapping("/{id}/comments/{commentId}")
    public ResponseEntity<Void> delete(@PathVariable long id, @PathVariable long commentId) {
        service.delete(id, commentId);
        return ResponseEntity.noContent().build();
    }
}
