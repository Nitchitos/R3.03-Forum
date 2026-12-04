package com.basespringboot.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.basespringboot.dto.ReplyRequest;
import com.basespringboot.dto.ReplyResponse;
import com.basespringboot.entity.Post;
import com.basespringboot.entity.Reply;
import com.basespringboot.exception.ResourceNotFoundException;
import com.basespringboot.repository.PostRepository;
import com.basespringboot.repository.ReplyRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ReplyService {

    private final ReplyRepository replyRepository;
    private final PostRepository postRepository;

    // Read All
    public List<ReplyResponse> findAll() {
        return replyRepository.findAll().stream().map(ReplyResponse::from).toList();
    }

    // Read Single
    public ReplyResponse findById(Long id) {
        return ReplyResponse.from(getReply(id));
    }

    // Read By Post
    public List<ReplyResponse> findByPost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new ResourceNotFoundException("Post Missing : " + postId);
        }
        return replyRepository.findByPost_PostId(postId).stream().map(ReplyResponse::from).toList();
    }

    // Create
    @Transactional
    public ReplyResponse create(ReplyRequest request) {
        Post post = postRepository.findById(request.PostId())
                .orElseThrow(() -> new ResourceNotFoundException("Post Missing : " + request.PostId()));

        Reply reply = new Reply(null, request.Reply_content(), post);
        return ReplyResponse.from(replyRepository.save(reply));
    }

    // Update
    @Transactional
    public ReplyResponse update(Long id, ReplyRequest request) {
        Reply reply = getReply(id);
        reply.setReplyContent(request.Reply_content());
        return ReplyResponse.from(reply);
    }

    // Delete
    @Transactional
    public void delete(Long id) {
        if (!replyRepository.existsById(id)) {
            throw new ResourceNotFoundException("Reply Missing : " + id);
        }
        replyRepository.deleteById(id);
    }

    private Reply getReply(Long id) {
        return replyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Reply Missing : " + id));
    }
}
