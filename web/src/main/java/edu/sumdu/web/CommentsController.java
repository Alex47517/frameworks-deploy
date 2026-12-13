package edu.sumdu.web;

import sumdu.edu.ua.core.service.CommentService;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.time.Instant;

@RestController
@RequestMapping("/comments")
public class CommentsController {
    private final CommentService service;

    public CommentsController(CommentService service) {
        this.service = service;
    }

    @PostMapping("/delete")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@RequestParam long bookId, @RequestParam long commentId,
                       @RequestParam(required = false) Instant createdAt) {
        service.delete(bookId, commentId, createdAt);
    }
}
