package com.basespringboot.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.basespringboot.dto.PostRequest;
import com.basespringboot.entity.Post;
import com.basespringboot.exception.ResourceNotFoundException;
import com.basespringboot.repository.PostRepository;

@Service
@Transactional(readOnly = true)
public class PostService {

    private final PostRepository postRepository;

    public PostService(PostRepository postRepository) {
        this.postRepository = postRepository;
    }

    // Read all (paginated)
    public Page<Post> findAll(Pageable pageable) {
        return postRepository.findAll(pageable);
    }

    // Search by title
    public Page<Post> search(String text, Pageable pageable) {
        return postRepository.findByTitleContainingIgnoreCase(text, pageable);
    }

    // Read single
    public Post findById(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post Missing : " + id));
    }

    // Create
    @Transactional
    public Post create(PostRequest request) {
        Post post = new Post();
        post.setPostTitle(request.title());
        post.setPostDesc(request.description());
        return postRepository.save(post);
    }

    // Update
    @Transactional
    public Post update(Long id, PostRequest request) {
        Post post = findById(id);
        post.setPostTitle(request.title());
        post.setPostDesc(request.description());
        return post;   // dirty checking sends the UPDATE at commit
    }

    // Delete (also deletes its replies thanks to cascade)
    @Transactional
    public void delete(Long id) {
        if (!postRepository.existsById(id)) {
            throw new ResourceNotFoundException("Post Missing : " + id);
        }
        postRepository.deleteById(id);
    }
}