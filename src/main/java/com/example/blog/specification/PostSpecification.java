package com.example.blog.specification;

import com.example.blog.entity.Post;
import com.example.blog.entity.Tag;
import com.example.blog.entity.User;

import jakarta.persistence.criteria.Join;
import jakarta.persistence.criteria.JoinType;

import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.List;

public class PostSpecification {

    // 1. Search by keyword
    public static Specification<Post> searchPosts(String keyword) {

        return (root, query, cb) -> {

            if (keyword == null || keyword.trim().isEmpty()) {
                return cb.conjunction();
            }

            String searchPattern = "%" + keyword.trim().toLowerCase() + "%";

            // Join Post with Author
            Join<Post, User> authorJoin =
                    root.join("author", JoinType.LEFT);

            // Join Post directly with Tag
            Join<Post, Tag> tagJoin =
                    root.join("tags", JoinType.LEFT);

            query.distinct(true);

            return cb.or(

                    cb.like(
                            cb.lower(root.get("title")),
                            searchPattern
                    ),

                    cb.like(
                            cb.lower(root.get("excerpt")),
                            searchPattern
                    ),

                    cb.like(
                            cb.lower(root.get("content")),
                            searchPattern
                    ),

                    cb.like(
                            cb.lower(authorJoin.get("name")),
                            searchPattern
                    ),

                    cb.like(
                            cb.lower(tagJoin.get("name")),
                            searchPattern
                    )
            );
        };
    }


    // 2. Filter by author name
    public static Specification<Post> hasAuthorName(String authorName) {

        return (root, query, cb) -> {

            if (authorName == null || authorName.trim().isEmpty()) {
                return cb.conjunction();
            }

            Join<Post, User> authorJoin =
                    root.join("author", JoinType.LEFT);

            return cb.like(
                    cb.lower(authorJoin.get("name")),
                    "%" + authorName.trim().toLowerCase() + "%"
            );
        };
    }


    // 3. Filter by published date range
    public static Specification<Post> hasPublishedDate(
            LocalDateTime fromDate,
            LocalDateTime toDate) {

        return (root, query, cb) -> {

            if (fromDate == null && toDate == null) {
                return cb.conjunction();
            }

            if (fromDate != null && toDate != null) {

                return cb.between(
                        root.get("publishedAt"),
                        fromDate,
                        toDate
                );
            }

            if (fromDate != null) {

                return cb.greaterThanOrEqualTo(
                        root.get("publishedAt"),
                        fromDate
                );
            }

            return cb.lessThanOrEqualTo(
                    root.get("publishedAt"),
                    toDate
            );
        };
    }


    // 4. Filter by tag IDs
    public static Specification<Post> hasAnyTag(List<Long> tagIds) {

        return (root, query, cb) -> {

            if (tagIds == null || tagIds.isEmpty()) {
                return cb.conjunction();
            }

            Join<Post, Tag> tagJoin =
                    root.join("tags", JoinType.INNER);

            query.distinct(true);

            return tagJoin.get("id").in(tagIds);
        };
    }
}