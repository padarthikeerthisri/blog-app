package com.example.blog.dto;

import java.util.List;

public class CreatePostDto {

    private String title;
    private String excerpt;
    private String content;
    private List<Long> tagIds;

    public String getTitle() {
        return title;
    }

    public String getExcerpt() {
        return excerpt;
    }

    public String getContent() {
        return content;
    }

    public List<Long> getTagIds() {
        return tagIds;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public void setExcerpt(String excerpt) {
        this.excerpt = excerpt;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public void setTagIds(List<Long> tagIds) {
        this.tagIds = tagIds;
    }
}