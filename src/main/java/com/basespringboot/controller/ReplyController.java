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
import com.basespringboot.service.ReplyService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/replies")
@RequiredArgsConstructor
public class ReplyController {

    private final ReplyService service;

    @GetMapping
    public List<ReplyResponse> findAll() {
        return service.findAll();
    }

    @GetMapping("/{id}")
    public ReplyResponse findById(@PathVariable Long id) {
        return service.findById(id);
    }

    @GetMapping("/post/{postId}")
    public List<ReplyResponse> findByPost(@PathVariable Long postId) {
        return service.findByPost(postId);
    }

    @PostMapping
    public ResponseEntity<ReplyResponse> create(@Valid @RequestBody ReplyRequest request) {
        ReplyResponse created = service.create(request);
        return ResponseEntity.created(URI.create("/api/replies/" + created.id())).body(created);
    }

    @PutMapping("/{id}")
    public ReplyResponse update(@PathVariable Long id, @Valid @RequestBody ReplyRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
