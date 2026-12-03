package com.basespringboot.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.basespringboot.entity.Post;

public interface PostRepository extends JpaRepository<Post, Long> {
    boolean existsByTitle(String PostTitle);
}
