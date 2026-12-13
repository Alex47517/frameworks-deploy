package edu.sumdu.web;

import edu.sumdu.core.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.Year;

@Controller
public class BookFormController {
    private final CatalogService catalog;

    private final MailService mail;

    private final sumdu.edu.ua.core.service.CommentService comments;

    public BookFormController(CatalogService catalog, MailService mail,
                              sumdu.edu.ua.core.service.CommentService comments) {
        this.comments = comments;
        this.mail = mail;
        this.catalog = catalog;
    }

    @ModelAttribute
    public void principal(java.security.Principal principal, jakarta.servlet.http.HttpServletRequest request, Model model) {
        model.addAttribute("admin", request.isUserInRole("ADMIN"));
        model.addAttribute("username", principal.getName());
    }

    @GetMapping("/books/{id}/edit")
    public String edit(@PathVariable long id, Model model) {
        model.addAttribute("book", catalog.book(id));
        return "book-form";
    }

    @PostMapping("/books/{id}/edit")
    public String change(@PathVariable long id, @ModelAttribute Book book) {
        catalog.book(id);
        catalog.save(new Book(id, book.title(), book.author(), book.year()));
        return "redirect:/books";
    }

    @PostMapping("/books/{id}/delete")
    public String remove(@PathVariable long id) {
        catalog.remove(id);
        return "redirect:/books";
    }

    @GetMapping("/books/problem")
    public String problem() {
        return "error/problem";
    }

    @GetMapping("/")
    public String home() {
        return "redirect:/books";
    }

    @GetMapping("/books")
    public String list(@RequestParam(defaultValue = "") String q,
                       @RequestParam(defaultValue = "1") int page, Model model) {
        var result = catalog.search(q, new PageRequest(page, 6, "-id"));
        model.addAttribute("books", result.items());
        model.addAttribute("page", page);
        model.addAttribute("more", page * 6L < result.total());
        model.addAttribute("q", q);
        return "books";
    }

    @GetMapping("/books/add")
    public String form(Model model) {
        model.addAttribute("book", new Book(0, "", "", Year.now().getValue()));
        return "book-form";
    }

    @PostMapping("/books/add")
    public String addBook(@ModelAttribute Book book) {
        Book saved = catalog.save(new Book(0, book.title(), book.author(), book.year()));
        mail.sendNewBookEmail(saved);
        return "redirect:/books";
    }

    @GetMapping("/books/{id}")
    public String detail(@PathVariable long id, Model model) {
        model.addAttribute("book", catalog.book(id));
        model.addAttribute("comments", catalog.comments(id));
        return "book";
    }

    @PostMapping("/comments/edit")
    public String editComment(@RequestParam long bookId, @RequestParam long commentId,
                              @RequestParam String text) {
        catalog.editComment(bookId, commentId, comments.validateText(text));
        return "redirect:/books/" + bookId;
    }

    @PostMapping("/comments")
    public String review(@RequestParam long bookId, java.security.Principal principal, @RequestParam String text) {
        catalog.add(bookId, principal.getName(), comments.validateText(text));
        return "redirect:/books/" + bookId;
    }
}
