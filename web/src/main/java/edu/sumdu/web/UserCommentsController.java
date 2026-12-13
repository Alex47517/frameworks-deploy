package edu.sumdu.web;

import edu.sumdu.core.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserCommentsController {
    private final CatalogService catalog;
    private final UserService users;

    public UserCommentsController(CatalogService catalog, UserService users) {
        this.catalog = catalog;
        this.users = users;
    }

    @GetMapping("/comments")
    public String mine(java.security.Principal principal) {
        return "redirect:/users/" + users.byName(principal.getName()).id() + "/comments";
    }

    @GetMapping("/users/{id}/comments")
    public String userComments(@PathVariable long id, Model model) {
        model.addAttribute("username", users.findById(id).username());
        model.addAttribute("comments", catalog.getCommentsByUser(id));
        return "user-comments";
    }
}
