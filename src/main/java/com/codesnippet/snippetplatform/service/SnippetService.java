package com.codesnippet.snippetplatform.service;

import com.codesnippet.snippetplatform.dto.CreateSnippetRequest;
import com.codesnippet.snippetplatform.dto.SnippetResponse;
import com.codesnippet.snippetplatform.dto.UpdateSnippetRequest;
import com.codesnippet.snippetplatform.entity.Snippet;
import com.codesnippet.snippetplatform.repository.SnippetRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SnippetService {

    @Autowired
    private SnippetRepository snippetRepository;

    public SnippetResponse createSnippet(CreateSnippetRequest request, UUID ownerId) {
        Snippet snippet = new Snippet();
        snippet.setTitle(request.getTitle());
        snippet.setContent(request.getContent());
        snippet.setLanguage(request.getLanguage());
        snippet.setOwnerId(ownerId);

        Snippet saved = snippetRepository.save(snippet);
        return toResponse(saved);
    }

    public SnippetResponse getSnippet(UUID snippetId) {
        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));
        return toResponse(snippet);
    }

    public List<SnippetResponse> getUserSnippets(UUID userId) {
        List<Snippet> snippets = snippetRepository.findByOwnerId(userId);
        return snippets.stream()
            .map(snippet -> toResponse(snippet))
            .collect(Collectors.toList());
    }

    public SnippetResponse updateSnippet(UUID snippetId, UpdateSnippetRequest request, UUID userId) {
        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));

        if (!snippet.getOwnerId().equals(userId)) {
            throw new RuntimeException("You don't own this snippet");
        }

        if (request.getTitle() != null) {
            snippet.setTitle(request.getTitle());
        }
        if (request.getContent() != null) {
            snippet.setContent(request.getContent());
        }
        if (request.getLanguage() != null) {
            snippet.setLanguage(request.getLanguage());
        }

        Snippet updated = snippetRepository.save(snippet);
        return toResponse(updated);
    }

    public void deleteSnippet(UUID snippetId, UUID userId) {
        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));

        if (!snippet.getOwnerId().equals(userId)) {
            throw new RuntimeException("You don't own this snippet");
        }

        snippetRepository.delete(snippet);
    }

    private SnippetResponse toResponse(Snippet snippet) {
        return new SnippetResponse(
            snippet.getId(),
            snippet.getTitle(),
            snippet.getContent(),
            snippet.getLanguage(),
            snippet.getOwnerId(),
            snippet.getCurrentVersion(),
            snippet.getCreatedAt(),
            snippet.getUpdatedAt()
        );
    }

}