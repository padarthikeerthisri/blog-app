package com.example.blog.repository;

import com.example.blog.entity.Post;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;

public interface PostRepository extends JpaRepository<Post, Long>,
        JpaSpecificationExecutor<Post> {

    // Fetch paginated posts along with author and tags
    @Override
    @EntityGraph(attributePaths = {"author", "tags"})
    Page<Post> findAll(Specification<Post> spec, Pageable pageable);

    // Fetch a single post along with author and tags
    @EntityGraph(attributePaths = {"author", "tags"})
    Optional<Post> findWithTagsById(Long id);
}