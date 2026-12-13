package edu.sumdu.web;

import org.springframework.web.bind.annotation.*;
import java.security.Principal;

@ControllerAdvice
public class Navigation {
    @ModelAttribute("currentUser")
    public String currentUser(Principal principal) {
        return principal == null ? null : principal.getName();
    }
}
