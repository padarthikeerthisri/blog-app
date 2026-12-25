package com.example.blog.controller;
import java.time.LocalDateTime;
import java.util.*;

import com.example.blog.entity.Tag;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import java.util.stream.Collectors;

import com.example.blog.entity.User;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.data.domain.Page;
import com.example.blog.entity.Comment;
import com.example.blog.entity.Post;
import com.example.blog.repository.UserRepository;
import com.example.blog.service.CommentService;
import com.example.blog.service.PostService;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/posts")

public class PostController {

    private final UserRepository userRepository;
    private final CommentService commentService;
    private final PostService postService;

    public PostController(PostService postService, UserRepository userRepository,CommentService commentService){
        this.postService = postService;
        this.userRepository = userRepository;
        this.commentService=commentService;
    }
    @PostConstruct
    public void init() {
        System.out.println("POST CONTROLLER INITIALIZED");
    }
    @GetMapping
    public String getAllPosts(
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "10") int limit,
            @RequestParam(required = false) String searchTerm,
            @RequestParam(required = false) String authorName,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime fromDate,

            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
            LocalDateTime toDate,

            @RequestParam(required = false, name = "tagId")
            List<Long> tagIds,
            @RequestParam(defaultValue = "desc") String sortDirection,
            @RequestParam(defaultValue = "title") String sortBy,

            Model model) {

        Page<Post> postPage = postService.getFilteredPosts(
                searchTerm,
                authorName,
                fromDate,
                toDate,
                tagIds,
                start,
                limit,
                sortBy,
                sortDirection
        );
        model.addAttribute("searchTerm", searchTerm);
        model.addAttribute("posts", postPage.getContent());
        model.addAttribute("currentPage", postPage.getNumber() + 1);
        model.addAttribute("totalPages", postPage.getTotalPages());
        model.addAttribute("limit", limit);

        // Preserve filter values when displaying the page
        model.addAttribute("authorName", authorName);
        model.addAttribute("fromDate", fromDate);
        model.addAttribute("toDate", toDate);
        model.addAttribute("selectedTagIds", tagIds);
        model.addAttribute("sortBy", sortBy);
        model.addAttribute("sortDirection", sortDirection);

        return "posts/posts";
    }
    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("post", new Post());
        //model.addAttribute("users", userRepository.findAll());
        model.addAttribute("tags", postService.getAllTags());
        model.addAttribute("selectedTagIds", Collections.emptySet());
        return "posts/form";
    }
 @PostMapping("/delete/{id}")
 public String deletePost(
         @PathVariable Long id,
         @AuthenticationPrincipal User currentUser,
         RedirectAttributes redirectAttributes) {

     boolean isAdmin = currentUser.getAuthorities()
             .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

     try {
         postService.deletePost(id, currentUser, isAdmin);

         redirectAttributes.addFlashAttribute(
                 "successMessage",
                 "Post deleted successfully!"
         );

     } catch (AccessDeniedException e) {

         redirectAttributes.addFlashAttribute(
                 "errorMessage",
                 "You cannot delete this post because you are not the owner."
         );
     }

     return "redirect:/posts";
 }
    @PostMapping
    public String createPost(
            @ModelAttribute("post") Post post,

            @AuthenticationPrincipal User currentUser,

            @RequestParam(value = "existingTagIds", required = false)
            List<Long> existingTagIds,

            @RequestParam(value = "newTagNames", required = false)
            String newTagNames) {

        postService.createPost(
                post,
                currentUser.getId(),
                existingTagIds,
                newTagNames
        );

        return "redirect:/posts";
    }
   /* @PostMapping
    public String createPost(
            @ModelAttribute("post") Post post,
            @AuthenticationPrincipal User currentUser,
            @RequestParam Long authorId,

            @RequestParam(value = "existingTagIds", required = false)
            List<Long> existingTagIds,

            @RequestParam(value = "newTagNames", required = false)
            String newTagNames) {

       // System.out.println("Existing Tag IDs: " + existingTagIds);
       // System.out.println("New Tag Names: " + newTagNames);

        postService.createPost(
                post,
                authorId,
                existingTagIds,
                newTagNames
        );

        return "redirect:/posts";
    }*/
  @GetMapping("/view/{id}")
  public String viewId(@PathVariable Long id, Model model) {


      Post post = postService.getPostById(id);

      List<Comment> comments = commentService.getCommentsByPost(id);

      model.addAttribute("post", post);
      model.addAttribute("comments", comments);


      return "posts/view";
  }
    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model,
            @AuthenticationPrincipal User currentUser,
            RedirectAttributes redirectAttributes) {

        Post post = postService.getPostById(id);

        boolean isAdmin = currentUser.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        if (!isAdmin &&
                !post.getAuthor().getId().equals(currentUser.getId())) {

            redirectAttributes.addFlashAttribute(
                    "errorMessage",
                    "You cannot edit this post because you are not the owner."
            );

            return "redirect:/posts";
        }

        model.addAttribute("post", post);
        model.addAttribute("users", userRepository.findAll());
        model.addAttribute("tags", postService.getAllTags());

        Set<Long> selectedTagIds = new HashSet<>();

        for (Tag tag : post.getTags()) {
            selectedTagIds.add(tag.getId());
        }
        model.addAttribute("selectedTagIds", selectedTagIds);

        return "posts/form";
    }
    @PostMapping("/update/{id}")
    public String updatePost(
            @PathVariable Long id,

            @ModelAttribute("post") Post post,

           // @RequestParam Long authorId,

            @RequestParam(value = "existingTagIds", required = false)
            List<Long> existingTagIds,

            @RequestParam(value = "newTagNames", required = false)
            String newTagNames,

            @AuthenticationPrincipal User currentUser) {

        boolean isAdmin = currentUser.getAuthorities()
                .contains(new SimpleGrantedAuthority("ROLE_ADMIN"));

        postService.updatePost(
                id,
                post,
                //authorId,
                existingTagIds,
                newTagNames,
                currentUser,
                isAdmin
        );

        return "redirect:/posts";
    }

}