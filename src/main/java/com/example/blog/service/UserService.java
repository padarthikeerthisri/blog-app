package com.example.blog.service;

import com.example.blog.entity.Post;
import com.example.blog.entity.Role;
import com.example.blog.entity.User;
import com.example.blog.repository.RoleRepository;
import com.example.blog.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(
            UserRepository userRepository,
            RoleRepository roleRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }
    // Create or update author
    public User saveUser(User user) {
        return userRepository.save(user);
    }

    // Get all authors
    public List<User> getAllUsers() {
        System.out.println("In user");
        return userRepository.findAll();
    }

    // Get author by ID
    public User registerUser(User user) {

        // Check whether email already exists
        if (userRepository.findByEmail(user.getEmail()).isPresent()) {
            throw new RuntimeException("Email already registered");
        }

        // Encode password
        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        // Assign default AUTHOR role
        Role authorRole = roleRepository.findByName("ROLE_AUTHOR")
                .orElseThrow(() ->
                        new RuntimeException("Author role not found")
                );

        user.setRoles(Set.of(authorRole));

        // Save user
        return userRepository.save(user);
    }
    public User getUserById(Long id) {
        System.out.print("getting user by id");
        Optional<User> u=userRepository.findById(id);
        if(u.isEmpty()){
             throw new RuntimeException("Post not found");
        }
        User user=u.get();
        System.out.println("returning user");
        return user;
    }
   public List<Post> getPostsByAuthor(Long authorId) {
        return userRepository.findPostsByAuthorId(authorId);
    }

    // Delete author
    public void deleteUser(Long id) {
        User user = getUserById(id);
        userRepository.delete(user);
    }
}