package com.basespringboot.repository;

import com.basespringboot.entity.*;
import org.springframework.stereotype.Repository;
import org.springframework.data.jpa.repository.JpaRepository;

@Repository 
public interface PostRepository extends JpaRepository<Post, Long> {
    // Checks if a post with the same title already exists
    boolean existsByTitle(String title);
}
