package com.example.blog.controller;

import com.example.blog.entity.Comment;
import com.example.blog.service.CommentService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/posts")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }
    @PostMapping("/{postId}/comments")
    public String addComment(
            @PathVariable Long postId,
            @ModelAttribute("newComment") Comment comment) {


        commentService.addComment(postId, comment);

        return "redirect:/posts/view/" + postId;
    }
    // Delete comment
    @PostMapping("/{postId}/comments/{commentId}/delete")
    public String deleteComment(
            @PathVariable Long postId,
            @PathVariable Long commentId) {

        commentService.deleteComment(postId, commentId);

        return "redirect:/posts/view/" + postId;
    }
}