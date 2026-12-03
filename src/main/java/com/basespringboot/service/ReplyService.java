package com.basespringboot.service;

import java.util.List;
import org.springframework.stereotype.Service;

import com.basespringboot.dto.ReplyRequest;
import com.basespringboot.entity.Post;
import com.basespringboot.entity.Reply;
import com.basespringboot.exception.ResourceNotFoundException;
import com.basespringboot.repository.*;
import jakarta.transaction.Transactional;

@Service
@Transactional
public class ReplyService {
    private final ReplyRepository replyRepository;
    private final PostRepository postRepository;

    public ReplyService(ReplyRepository replyRepository, PostRepository postRepository) {
        this.postRepository = postRepository;
        this.replyRepository = replyRepository;
    }

    // Read All
    public List<Reply> findAll() {
        return replyRepository.findAll();
    }

    // Read Single
    public Reply findById(Long id) {
        return replyRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Reply Missing : "));
    }

    // Read By Post
    public List<Reply> findByPost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post Missing : " + postId);
        }
        return replyRepository.findByPostId(postId);
    }


    @Transactional
    public Reply create(ReplyRequest request) {
        Post post = postRepository.findById(request.PostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post Missing : " + request.PostId()));

        Reply reply = new Reply();
        reply.setReplyContent(request.Reply_content());
        reply.setPostId(post);
        return replyRepository.save(reply);
    }

    // UPDATE
    @Transactional
    public Reply update(Long id, ReplyRequest request) {
        Reply reply = findById(id);
        reply.setReplyContent(request.Reply_content()); 
        return reply;
    }

    // DELETE
    @Transactional
    public void delete(Long id) {
        if (!replyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reply introuvable : " + id);
        }
        replyRepository.deleteById(id);
    }
}
