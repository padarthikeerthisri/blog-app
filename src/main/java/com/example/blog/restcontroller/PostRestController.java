package com.example.blog.restcontroller;

import com.example.blog.dto.CreatePostDto;
import com.example.blog.dto.PostDto;
import com.example.blog.entity.Post;
import com.example.blog.entity.User;
import com.example.blog.service.PostService;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/posts")
public class PostRestController {

    private final PostService postService;

    public PostRestController(PostService postService) {
        this.postService = postService;
    }

    // Get all posts with pagination and sorting
    @GetMapping
    public List<PostDto> getAllPosts(
            @RequestParam(defaultValue = "1") int start,
            @RequestParam(defaultValue = "30") int limit,
            @RequestParam(defaultValue = "publishedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDirection) {

        return postService.getAllPosts(
                        start,
                        limit,
                        sortBy,
                        sortDirection
                )
                .getContent()
                .stream()
                .map(this::convertToDTO)
                .toList();
    }

    // Get post by ID
    @GetMapping("/{id}")
    public PostDto getPostById(@PathVariable Long id) {

        Post post = postService.getPostById(id);

        return convertToDTO(post);
    }

    // Convert Post entity to PostDTO
    private PostDto convertToDTO(Post post) {

        return new PostDto(
                post.getId(),
                post.getTitle(),
                post.getExcerpt(),
                post.getContent(),
                post.getAuthor().getName(),
                post.getPublishedAt(),
                post.getTags()
                        .stream()
                        .map(tag -> tag.getName())
                        .toList()
        );
    }

    // Create a new post
    @PostMapping
    public PostDto createPost(
            @RequestBody CreatePostDto dto,
            @AuthenticationPrincipal User currentUser) {

        Post post = new Post();

        post.setTitle(dto.getTitle());
        post.setExcerpt(dto.getExcerpt());
        post.setContent(dto.getContent());

        Post savedPost = postService.createPost(
                post,
                currentUser.getId(),
                dto.getTagIds(),
                null
        );

        return convertToDTO(savedPost);
    }
}