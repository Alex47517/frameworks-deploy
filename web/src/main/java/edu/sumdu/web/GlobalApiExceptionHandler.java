package edu.sumdu.web;

import sumdu.edu.ua.core.service.*;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.http.ResponseEntity;
import java.util.Map;
import org.slf4j.*;

@RestControllerAdvice(assignableTypes = CommentsController.class)
public class GlobalApiExceptionHandler {
    private static final Logger log = LoggerFactory.getLogger(GlobalApiExceptionHandler.class);

    @ExceptionHandler({InvalidCommentDeleteException.class, CommentTooOldException.class,
            InvalidCommentTextException.class})
    public ResponseEntity<Map<String,String>> bad(RuntimeException ex) {
        return problem(400, ex.getMessage());
    }

    @ExceptionHandler({MissingServletRequestParameterException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Map<String,String>> malformed() {
        return problem(400, "Некоректні параметри запиту");
    }

    @ExceptionHandler(BookNotFoundException.class)
    public ResponseEntity<Map<String,String>> missing(BookNotFoundException ex) {
        return problem(404, ex.getMessage());
    }

    private ResponseEntity<Map<String,String>> problem(int code, String message) {
        log.warn("{} {}", code, message);
        return ResponseEntity.status(code).body(Map.of("error", message));
    }
}
