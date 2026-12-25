package com.example.blog.service;

import com.example.blog.entity.Post;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;

import com.example.blog.repository.PostRepository;
import com.example.blog.repository.TagRepository;
import com.example.blog.repository.UserRepository;

import com.example.blog.specification.PostSpecification;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;

@Service
@Transactional
public class PostService {

    private final PostRepository postRepository;
    private final UserRepository userRepository;
    private final TagRepository tagRepository;

    public PostService(
            PostRepository postRepository,
            UserRepository userRepository,
            TagRepository tagRepository) {

        this.postRepository = postRepository;
        this.userRepository = userRepository;
        this.tagRepository = tagRepository;
    }

    // Get all posts with pagination
    public Page<Post> getAllPosts(int start, int limit,String sortBy,String sortDirection) {

      //  int pageNumber = (start - 1) / limit;
        Sort.Direction direction =
                "asc".equalsIgnoreCase(sortDirection)
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        if (!List.of("publishedAt", "title").contains(sortBy)) {
            sortBy = "publishedAt";
            direction = Sort.Direction.DESC;
        }

        Sort sort = Sort.by(direction, sortBy);

        Pageable pageable =
                PageRequest.of((start - 1) / limit, limit, sort);

        //Pageable pageable = PageRequest.of(pageNumber, limit);

        return postRepository.findAll(pageable);
    }

    // Get all available tags
    public List<Tag> getAllTags() {

        return tagRepository.findAll();
    }

    // Create a new post with existing and new tags
    public Post createPost(
            Post post,
            Long authorId,
            List<Long> existingTagIds,
            String newTagNames) {

        User author = userRepository.findById(authorId)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        post.setAuthor(author);

        addTagsToPost(post, existingTagIds, newTagNames);

        return postRepository.save(post);
    }

    // Update an existing post and its tags
    /*
    public Post updatePost(
            Long id,
            Post request,
           // Long authorId,
            List<Long> existingTagIds,
            String newTagNames,
            User currentUser,
            boolean isAdmin) {

        Post post = postRepository.findWithTagsById(id)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        // Check ownership
        checkPostOwnership(post, currentUser, isAdmin);

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setExcerpt(request.getExcerpt());
        post.setIsPublished(request.getIsPublished());

        if (request.getPublishedAt() != null) {
            post.setPublishedAt(request.getPublishedAt());
        }

        // Only admin can change the post author
        if (isAdmin) {

            User author = userRepository.findById(authorId)
                    .orElseThrow(() ->
                            new RuntimeException("User not found"));

            post.setAuthor(author);
        }

        // Remove previous tag associations
        for (Tag tag : new HashSet<>(post.getTags())) {
            tag.getPosts().remove(post);
        }

        post.getTags().clear();

        // Add selected existing tags and new tags
        addTagsToPost(post, existingTagIds, newTagNames);

        return postRepository.save(post);
    }*/
    public Post updatePost(
            Long id,
            Post request,
            List<Long> existingTagIds,
            String newTagNames,
            User currentUser,
            boolean isAdmin) {

        Post post = postRepository.findWithTagsById(id)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        // Check ownership
        checkPostOwnership(post, currentUser, isAdmin);

        post.setTitle(request.getTitle());
        post.setContent(request.getContent());
        post.setExcerpt(request.getExcerpt());
        post.setIsPublished(request.getIsPublished());

        if (request.getPublishedAt() != null) {
            post.setPublishedAt(request.getPublishedAt());
        }

        // Keep the existing author unchanged.

        // Remove previous tag associations
        for (Tag tag : new HashSet<>(post.getTags())) {
            tag.getPosts().remove(post);
        }

        post.getTags().clear();

        // Add selected existing tags and new tags
        addTagsToPost(post, existingTagIds, newTagNames);

        return postRepository.save(post);
    }

    // Add existing tags and create new tags when necessary
    private void addTagsToPost(
            Post post,
            List<Long> existingTagIds,
            String newTagNames) {

        // Add existing tags
        if (existingTagIds != null) {

            for (Long tagId : existingTagIds) {

                Tag tag = tagRepository.findById(tagId)
                        .orElseThrow(() ->
                                new RuntimeException("Tag not found: " + tagId));

                post.addTag(tag);
            }
        }

        // Add new tags
        if (newTagNames != null && !newTagNames.trim().isEmpty()) {

            String[] names = newTagNames.split(",");

            List<Tag> allTags = tagRepository.findAll();

            for (String name : names) {

                String tagName = name.trim();

                if (tagName.isEmpty()) {
                    continue;
                }

                // Check whether this tag already exists
                Tag tag = allTags.stream()
                        .filter(existingTag ->
                                existingTag.getName().equalsIgnoreCase(tagName))
                        .findFirst()
                        .orElse(null);

                // Create tag if it does not exist
                if (tag == null) {

                    tag = new Tag();
                    tag.setName(tagName);

                    tag = tagRepository.save(tag);

                    allTags.add(tag);
                }

                post.addTag(tag);
            }
        }
    }

    // Delete a post
    public void deletePost(
            Long id,
            User currentUser,
            boolean isAdmin) {

        Post post = postRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        checkPostOwnership(post, currentUser, isAdmin);

        postRepository.delete(post);
    }

    // Get one post with author and tags
    @Transactional(readOnly = true)
    public Post getPostById(Long id) {

        return postRepository.findWithTagsById(id)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));
    }

    // Get filtered posts with pagination
   /* public Page<Post> getFilteredPosts(
            String searchTerm,
            String authorName,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            List<Long> tagIds,
            int start,
            int limit) {

        Specification<Post> spec = Specification
                .where(PostSpecification.searchPosts(searchTerm))
                .and(PostSpecification.hasAuthorName(authorName))
                .and(PostSpecification.hasPublishedDate(fromDate, toDate))
                .and(PostSpecification.hasAnyTag(tagIds));

        int pageNumber = (start - 1) / limit;

        Pageable pageable = PageRequest.of(pageNumber, limit);

        return postRepository.findAll(spec, pageable);
    }*/
    // Get filtered posts with pagination and sorting
    public Page<Post> getFilteredPosts(
            String searchTerm,
            String authorName,
            LocalDateTime fromDate,
            LocalDateTime toDate,
            List<Long> tagIds,
            int start,
            int limit,
            String sortBy,
            String sortDirection) {

        Specification<Post> spec = Specification
                .where(PostSpecification.searchPosts(searchTerm))
                .and(PostSpecification.hasAuthorName(authorName))
                .and(PostSpecification.hasPublishedDate(fromDate, toDate))
                .and(PostSpecification.hasAnyTag(tagIds));

        // Validate the sorting field
        if (!List.of("publishedAt", "title").contains(sortBy)) {
            sortBy = "publishedAt";
        }

        // Determine sorting direction
        Sort.Direction direction =
                "asc".equalsIgnoreCase(sortDirection)
                        ? Sort.Direction.ASC
                        : Sort.Direction.DESC;

        // Create sorting object
        Sort sort = Sort.by(direction, sortBy);

        // Create pagination and sorting object
        int pageNumber = (start - 1) / limit;

        Pageable pageable = PageRequest.of(
                pageNumber,
                limit,
                sort
        );

        // Execute filtering, sorting and pagination
        return postRepository.findAll(spec, pageable);
    }

    // Update post without changing tags
    public void updateId(Long id, Post updatedPost) {

        Post existingPost = postRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Post not found"));

        existingPost.setTitle(updatedPost.getTitle());
        existingPost.setContent(updatedPost.getContent());
        existingPost.setExcerpt(updatedPost.getExcerpt());
        existingPost.setIsPublished(updatedPost.getIsPublished());

        if (updatedPost.getPublishedAt() != null) {
            existingPost.setPublishedAt(updatedPost.getPublishedAt());
        }

        postRepository.save(existingPost);
    }

    // Check post ownership
    private void checkPostOwnership(
            Post post,
            User currentUser,
            boolean isAdmin) {

        if (isAdmin) {
            return;
        }

        if (!post.getAuthor().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to modify this post"
            );
        }
    }
}