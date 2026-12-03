package com.basespringboot.controller;

import java.net.URI;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.basespringboot.dto.ReplyRequest;
import com.basespringboot.dto.ReplyResponse;
import com.basespringboot.entity.Reply;
import com.basespringboot.service.ReplyService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/replies")
public class ReplyController {

    private final ReplyService service;

    public ReplyController(ReplyService service) {
        this.service = service;
    }

    @GetMapping
    public List<ReplyResponse> findAll() {
        return service.findAll().stream().map(this::toResponse).toList();
    }

    @GetMapping("/{id}")
    public ReplyResponse findById(@PathVariable Long id) {
        return toResponse(service.findById(id));
    }

    @GetMapping("/post/{postId}")
    public List<ReplyResponse> findByPost(@PathVariable Long postId) {
        return service.findByPost(postId).stream().map(this::toResponse).toList();
    }

    @PostMapping
    public ResponseEntity<ReplyResponse> create(@Valid @RequestBody ReplyRequest request) {
        Reply created = service.create(request);
        URI location = URI.create("/api/replies/" + created.getReplyId());
        return ResponseEntity.created(location).body(toResponse(created));
    }

    @PutMapping("/{id}")
    public ReplyResponse update(@PathVariable Long id, @Valid @RequestBody ReplyRequest request) {
        return toResponse(service.update(id, request));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }

    private ReplyResponse toResponse(Reply reply) {
        return new ReplyResponse(reply.getReplyId(), reply.getReplyContent(), reply.getPostId().getPostId());
    }
}