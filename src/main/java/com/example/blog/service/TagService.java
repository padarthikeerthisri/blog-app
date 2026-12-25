package com.example.blog.service;

import com.example.blog.entity.Tag;
import com.example.blog.repository.TagRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TagService {

    private final TagRepository tagRepository;

    public TagService(TagRepository tagRepository) {
        this.tagRepository = tagRepository;
    }

    // Create Tag
    public Tag createTag(Tag tag) throws RuntimeException {

        if (tagRepository.existsByName(tag.getName())) {
            throw new RuntimeException("Tag already exists");
        }

        return tagRepository.save(tag);
    }

    // Get All Tags
    public List<Tag> getAllTags() {
        return tagRepository.findAll();
    }

    // Get Tag By ID
    public Tag getTagById(Long id) {
        return tagRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Tag not found"));
    }

    // Update Tag
    public Tag updateTag(Long id, Tag updatedTag) {

        Tag existingTag = getTagById(id);

        if (tagRepository.existsByName(updatedTag.getName())
                && !existingTag.getName().equalsIgnoreCase(updatedTag.getName())) {
            throw new RuntimeException("Tag already exists");
        }

        existingTag.setName(updatedTag.getName());

        return tagRepository.save(existingTag);
    }

    // Delete Tag
    public void deleteTag(Long id) {

        Tag tag = getTagById(id);

        tagRepository.delete(tag);
    }
}