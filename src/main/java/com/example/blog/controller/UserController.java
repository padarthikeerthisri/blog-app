package com.example.blog.controller;
import java.util.*;

import com.example.blog.entity.Post;
import com.example.blog.entity.User;
import com.example.blog.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/authors")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Display all authors
    @GetMapping
    public String getAllAuthors(Model model) {
        model.addAttribute("authors", userService.getAllUsers());
        return "posts/authors";
    }

    // Display author creation form
    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("author", new User());
        return "posts/create-author";
    }

    // Save author
    @PostMapping
    public String createAuthor(@ModelAttribute("author") User user) {
        userService.saveUser(user);
        return "redirect:/authors";
    }

    //display author details
    @GetMapping("/{id}")
    public String getAuthorDetails(@PathVariable Long id, Model model) {

        User author = userService.getUserById(id);
        List<Post> posts = userService.getPostsByAuthor(id);

        model.addAttribute("author", author);
        model.addAttribute("posts", posts);

        return "posts/author-details";
    }


    // Display edit form
    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable Long id, Model model) {
        model.addAttribute("author", userService.getUserById(id));
        return "posts/edit-author";
    }

    // Update author
    @PostMapping("/{id}")
    public String updateAuthor(
            @PathVariable Long id,
            @ModelAttribute("author") User user) {

        user.setId(id);
        userService.saveUser(user);

        return "redirect:/authors";
    }

    // Delete author
    @PostMapping("/{id}/delete")
    public String deleteAuthor(@PathVariable Long id) {
        userService.deleteUser(id);
        return "redirect:/authors";
    }
}