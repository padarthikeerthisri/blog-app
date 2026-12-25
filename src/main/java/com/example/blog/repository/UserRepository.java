package com.example.blog.repository; // Change to match your base package

import com.example.blog.entity.Post;
import com.example.blog.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    //Optional<User> findByUsername(String username);
    Optional<User> findByEmail(String email);

    @Query("SELECT p FROM Post p WHERE p.author.id = :authorId")
    List<Post> findPostsByAuthorId(@Param("authorId") Long authorId);
}