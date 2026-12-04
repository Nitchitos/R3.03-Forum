package com.basespringboot.dto;

import com.basespringboot.entity.Reply;

public record ReplyResponse(Long id, String content, Long postId) {

    public static ReplyResponse from(Reply reply) {
        return new ReplyResponse(reply.getReplyId(), reply.getReplyContent(), reply.getPost().getPostId());
    }
}
