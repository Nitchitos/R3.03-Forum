package com.basespringboot.dto;

import com.basespringboot.entity.Post;

public record PostResponse(Long id, String title, String description) {

    public static PostResponse from(Post post) {
        return new PostResponse(post.getPostId(), post.getPostTitle(), post.getPostDesc());
    }
}
