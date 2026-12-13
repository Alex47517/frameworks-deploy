package edu.sumdu.web;

import org.springframework.web.bind.annotation.*;
import java.util.NoSuchElementException;
import org.springframework.http.HttpStatus;

@ControllerAdvice(assignableTypes = {BookFormController.class, UserCommentsController.class})
public class PageErrors {
    @ExceptionHandler({sumdu.edu.ua.core.service.InvalidCommentTextException.class, IllegalArgumentException.class})
    public String invalid(RuntimeException ex, org.springframework.web.servlet.mvc.support.RedirectAttributes attrs) {
        attrs.addFlashAttribute("problem", ex.getMessage());
        return "redirect:/books/problem";
    }

    @ExceptionHandler(NoSuchElementException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String missing() { return "error/404"; }
}
