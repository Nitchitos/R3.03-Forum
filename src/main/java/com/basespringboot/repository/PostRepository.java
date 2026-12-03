package com.basespringboot.repository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.basespringboot.entity.Post;

public interface PostRepository extends JpaRepository<Post, Long> {

    // Search in the title (paginated)
    Page<Post> findByTitleContainingIgnoreCase(String text, Pageable pageable);

    // Duplicate check before creating
    boolean existsByTitle(String PostTitle);
}