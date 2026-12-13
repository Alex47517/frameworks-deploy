package edu.sumdu.web;

import edu.sumdu.core.CatalogService;
import java.util.NoSuchElementException;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@RestControllerAdvice(assignableTypes = BookController.class)
public class CatalogErrors {
    public record Problem(int status, String error) {}

    @ExceptionHandler({IllegalArgumentException.class, MethodArgumentTypeMismatchException.class,
            HttpMessageNotReadableException.class})
    public ResponseEntity<Problem> invalid() {
        return problem(400, "Invalid request");
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Problem> missing() {
        return problem(404, "Not found");
    }

    @ExceptionHandler(CatalogService.ExpiredCommentException.class)
    public ResponseEntity<Problem> expired() {
        return problem(409, "Deletion period expired");
    }

    private ResponseEntity<Problem> problem(int code, String message) {
        return ResponseEntity.status(code).contentType(
                org.springframework.http.MediaType.parseMediaType("application/json;charset=UTF-8"))
                .body(new Problem(code, message));
    }
}
