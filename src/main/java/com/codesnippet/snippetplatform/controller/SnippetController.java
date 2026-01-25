package com.codesnippet.snippetplatform.controller;

import com.codesnippet.snippetplatform.dto.*;
import com.codesnippet.snippetplatform.entity.EventHistory;
import com.codesnippet.snippetplatform.entity.User;
import com.codesnippet.snippetplatform.repository.EventHistoryRepository;
import com.codesnippet.snippetplatform.repository.UserRepository;
import com.codesnippet.snippetplatform.service.CollaborationService;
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

    @Autowired
    private CollaborationService collaborationService;

    @Autowired
    private EventHistoryRepository eventHistoryRepository;

    @PostMapping
    public ResponseEntity<SnippetResponse> createSnippet(@Valid @RequestBody CreateSnippetRequest request) {
        UUID userId = getCurrentUserId();
        SnippetResponse response = snippetService.createSnippet(request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SnippetResponse> getSnippet(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        SnippetResponse response = snippetService.getSnippet(id, userId);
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

    @PostMapping("/{id}/collaborators")
    public ResponseEntity<CollaboratorResponse> shareSnippet(@PathVariable UUID id, @Valid @RequestBody ShareSnippetRequest request) {
        UUID userId = getCurrentUserId();
        CollaboratorResponse response = collaborationService.shareSnippet(id, request, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}/collaborators")
    public ResponseEntity<List<CollaboratorResponse>> getCollaborators(@PathVariable UUID id) {
        UUID userId = getCurrentUserId();
        List<CollaboratorResponse> collaborators = collaborationService.getCollaborators(id, userId);
        return ResponseEntity.ok(collaborators);
    }

    @PutMapping("/{id}/collaborators/{userId}")
    public ResponseEntity<CollaboratorResponse> updateCollaboratorPermission(@PathVariable UUID id, @PathVariable UUID userId, @RequestBody UpdatePermissionRequest request) {
        UUID ownerId = getCurrentUserId();
        CollaboratorResponse response = collaborationService.updatePermission(id, userId, request.getPermission(), ownerId);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}/collaborators/{userId}")
    public ResponseEntity<?> removeCollaborator(@PathVariable UUID id, @PathVariable UUID userId) {
        UUID ownerId = getCurrentUserId();
        collaborationService.removeCollaborator(id, userId, ownerId);
        return ResponseEntity.ok("Collaborator removed successfully");
    }

    @GetMapping("/{snippetId}/history")
    public ResponseEntity<List<EventHistory>> getHistory(@PathVariable UUID snippetId) {
        UUID userId = getCurrentUserId();
        collaborationService.checkAccess(snippetId, userId);
        List<EventHistory> history = eventHistoryRepository.findBySnippetIdOrderByTimestampAsc(snippetId);
        return ResponseEntity.ok(history);
    }

    private UUID getCurrentUserId() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth.getName();
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        return user.getId();
    }

}