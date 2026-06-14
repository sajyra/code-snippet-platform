package com.codesnippet.snippetplatform.service;

import com.codesnippet.snippetplatform.dto.CreateSnippetRequest;
import com.codesnippet.snippetplatform.dto.SnippetResponse;
import com.codesnippet.snippetplatform.dto.UpdateSnippetRequest;
import com.codesnippet.snippetplatform.entity.Snippet;
import com.codesnippet.snippetplatform.entity.SnippetCollaborator;
import com.codesnippet.snippetplatform.event.SnippetCreatedEvent;
import com.codesnippet.snippetplatform.event.SnippetDeletedEvent;
import com.codesnippet.snippetplatform.event.SnippetEditedEvent;
import com.codesnippet.snippetplatform.lock.LockService;
import com.codesnippet.snippetplatform.repository.SnippetCollaboratorRepository;
import com.codesnippet.snippetplatform.repository.SnippetRepository;
import org.redisson.api.RLock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class SnippetService {

    @Autowired
    private SnippetRepository snippetRepository;

    @Autowired
    private SnippetCollaboratorRepository collaboratorRepository;

    @Autowired
    private CollaborationService collaborationService;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    @Autowired
    private LockService lockService;

    public SnippetResponse createSnippet(CreateSnippetRequest request, UUID ownerId) {
        Snippet snippet = new Snippet();
        snippet.setTitle(request.getTitle());
        snippet.setContent(request.getContent());
        snippet.setLanguage(request.getLanguage());
        snippet.setOwnerId(ownerId);

        Snippet saved = snippetRepository.save(snippet);
        SnippetCollaborator ownerCollaboration = new SnippetCollaborator();
        ownerCollaboration.setSnippetId(saved.getId());
        ownerCollaboration.setUserId(ownerId);
        ownerCollaboration.setPermission(SnippetCollaborator.Permission.OWNER);
        collaboratorRepository.save(ownerCollaboration);

        SnippetCreatedEvent event = new SnippetCreatedEvent(ownerId, LocalDateTime.now(), saved.getId(),
            saved.getTitle(), saved.getContent(), saved.getLanguage());
        kafkaProducerService.publishSnippetCreatedEvent(event);

        return toResponse(saved);
    }

    public SnippetResponse getSnippet(UUID snippetId, UUID userId) {

        collaborationService.checkAccess(snippetId, userId);
        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));
        return toResponse(snippet);
    }

    public List<SnippetResponse> getUserSnippets(UUID userId) {
        List<SnippetCollaborator> collaborations = collaboratorRepository.findByUserId(userId);
        List<UUID> snippetIds = collaborations.stream()
            .map(SnippetCollaborator::getSnippetId)
            .collect(Collectors.toList());
        List<Snippet> snippets = snippetRepository.findAllById(snippetIds);

        return snippets.stream()
            .map(snippet -> toResponse(snippet))
            .collect(Collectors.toList());
    }

    public SnippetResponse updateSnippet(UUID snippetId, UpdateSnippetRequest request, UUID userId) {
        collaborationService.checkEditPermission(snippetId, userId);

        RLock lock = lockService.acquireSnippetLock(snippetId);
        if (lock == null) {
            throw new RuntimeException("Snippet is currently being edited by another user. Please try again later.");
        }

        try {

            Snippet snippet = snippetRepository.findById(snippetId)
                .orElseThrow(() -> new RuntimeException("Snippet not found"));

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

            SnippetEditedEvent event = new SnippetEditedEvent(userId, LocalDateTime.now(), updated.getId(), updated.getTitle(),
                updated.getContent(), updated.getLanguage(), updated.getCurrentVersion());
            kafkaProducerService.publishSnippetEditedEvent(event);

            return toResponse(updated);
        } finally {
            lockService.releaseLock(lock);
        }
    }

    @Transactional
    public void deleteSnippet(UUID snippetId, UUID userId) {
        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));

        if (!snippet.getOwnerId().equals(userId)) {
            throw new RuntimeException("You don't own this snippet");
        }
        SnippetDeletedEvent event = new SnippetDeletedEvent(userId, LocalDateTime.now(),snippetId, snippet.getTitle());
        kafkaProducerService.publishSnippetDeletedEvent(event);
        collaboratorRepository.deleteBySnippetId(snippetId);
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