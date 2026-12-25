package com.example.blog.dto;

import java.time.LocalDateTime;
import java.util.List;

public class PostDto{

    private Long id;
    private String title;
    private String excerpt;
    private String content;
    private String authorName;
    private LocalDateTime publishedAt;
    private List<String> tags;

    // Constructor
    public PostDto(Long id, String title, String excerpt,
                    String content, String authorName,
                    LocalDateTime publishedAt, List<String> tags) {

        this.id = id;
        this.title = title;
        this.excerpt = excerpt;
        this.content = content;
        this.authorName = authorName;
        this.publishedAt = publishedAt;
        this.tags = tags;
    }

    // Getters
    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public String getContent() {
        return content;
    }

    public String getAuthorName() {
        return authorName;
    }

    public LocalDateTime getPublishedAt() {
        return publishedAt;
    }

    public List<String> getTags() {
        return tags;
    }
}