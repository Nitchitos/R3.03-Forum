package com.basespringboot.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import com.basespringboot.entity.Reply;

public interface ReplyRepository extends JpaRepository<Reply, Long> {
    // All replies to a post
    List<Reply> findByPost_PostId(Long postId);

    // Search in the reply's own text
    List<Reply> findByReplyContainingIgnoreCase(String text);

    // Number of replies of a post
    long countByPostId(Long postId);
}
