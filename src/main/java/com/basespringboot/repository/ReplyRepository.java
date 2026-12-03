package com.basespringboot.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.basespringboot.entity.Reply;

public interface ReplyRepository extends JpaRepository<Reply, Long> {

    // Replies of a post (champ "Post" dans Reply, puis "PostId" dans Post)
    List<Reply> findByPost_PostId(Long postId);

    // Search in the reply's text
    List<Reply> findByReplyContentContainingIgnoreCase(String text);
}