package com.basespringboot.service;

import java.util.ArrayList;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.basespringboot.dto.PostRequest;
import com.basespringboot.dto.PostResponse;
import com.basespringboot.entity.Post;
import com.basespringboot.exception.ResourceNotFoundException;
import com.basespringboot.repository.PostRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;

    // Read all (paginated)
    public Page<PostResponse> findAll(Pageable pageable) {
        return postRepository.findAll(pageable).map(PostResponse::from);
    }

    // Read single
    public PostResponse findById(Long id) {
        return PostResponse.from(getPost(id));
    }

    // Create
    @Transactional
    public PostResponse create(PostRequest request) {
        Post post = new Post(null, request.title(), request.description(), new ArrayList<>());
        return PostResponse.from(postRepository.save(post));
    }

    // Update
    @Transactional
    public PostResponse update(Long id, PostRequest request) {
        Post post = getPost(id);
        post.setPostTitle(request.title());
        post.setPostDesc(request.description());
        return PostResponse.from(post);   // dirty checking sends the UPDATE at commit
    }

    // Delete (also deletes its replies thanks to cascade)
    @Transactional
    public void delete(Long id) {
        if (!postRepository.existsById(id)) {
            throw new ResourceNotFoundException("Post Missing : " + id);
        }
        postRepository.deleteById(id);
    }

    private Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post Missing : " + id));
    }
}
