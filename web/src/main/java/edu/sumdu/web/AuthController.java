package edu.sumdu.web;

import edu.sumdu.core.AccountDetailsService;
import org.springframework.stereotype.Controller;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.ui.Model;
import org.springframework.http.HttpStatus;

@Controller
public class AuthController {
    private final AccountDetailsService accounts;
    private final MailService mail;
    @Value("${catalog.confirm}") boolean confirmation;
    @Value("${app.base-url}") String baseUrl;

    public AuthController(AccountDetailsService accounts, MailService mail) {
        this.accounts = accounts;
        this.mail = mail;
    }

    @GetMapping("/login")
    public String login() { return "auth/login"; }

    @GetMapping("/register")
    public String register() { return "auth/register"; }

    @PostMapping("/register")
    public String register(@RequestParam String username, @RequestParam String password,
                           @RequestParam(defaultValue = "") String email, Model model) {
        try {
            if (confirmation && !email.matches("[A-Za-z0-9._+-]+@[A-Za-z0-9.-]+[.][A-Za-z]{2,}"))
                throw new IllegalArgumentException();
            String code = accounts.register(username, password, confirmation);
            if (confirmation) {
                String url = baseUrl + "/confirm?code=" + code;
                if (!mail.send(email, "Підтвердження", "<a href='" + url + "'>Підтвердити</a>"))
                    return "redirect:/login?mailError";
                return "redirect:/login?sent";
            }
            return "redirect:/login?registered";
        } catch (IllegalArgumentException e) {
            model.addAttribute("invalid", true);
            return "auth/register";
        }
    }

    @GetMapping("/confirm")
    public String confirm(@RequestParam String code) {
        return accounts.confirm(code) ? "redirect:/login?registered" : "redirect:/login?error";
    }

    @RequestMapping("/403")
    @ResponseStatus(HttpStatus.FORBIDDEN)
    public String forbidden() { return "error/403"; }

    @GetMapping("/404")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String missing() { return "error/404"; }
}
