package com.codesnippet.snippetplatform.controller;

import com.codesnippet.snippetplatform.dto.CreateSnippetRequest;
import com.codesnippet.snippetplatform.dto.SnippetResponse;
import com.codesnippet.snippetplatform.dto.UpdateSnippetRequest;
import com.codesnippet.snippetplatform.entity.User;
import com.codesnippet.snippetplatform.repository.UserRepository;
import com.codesnippet.snippetplatform.service.SnippetService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/snippets")
public class SnippetController {

    @Autowired
    private SnippetService snippetService;

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<SnippetResponse> createSnippet(@Valid @RequestBody CreateSnippetRequest request) {
        UUID userId = getCurrentUserId();
        SnippetResponse response = snippetService.createSnippet(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SnippetResponse> getSnippet(@PathVariable UUID id) {
        SnippetResponse response = snippetService.getSnippet(id);
        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<SnippetResponse>> getUserSnippets() {
        UUID userId = getCurrentUserId();
        List<SnippetResponse> snippets = snippetService.getUserSnippets(userId);
        return ResponseEntity.ok(snippets);
    }

    @PutMapping("/{id}")
    public ResponseEntity<SnippetResponse> updateSnippet(@PathVariable UUID id, @RequestBody UpdateSnippetRequest request) {
        UUID userId = getCurrentUserId();
        SnippetResponse response = snippetService.updateSnippet(id, request, userId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteSnippet(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        snippetService.deleteSnippet(id, userId);
        return ResponseEntity.ok("Snippet deleted successfully");
    }

    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }

}