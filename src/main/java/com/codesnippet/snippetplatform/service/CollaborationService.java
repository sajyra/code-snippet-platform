package com.codesnippet.snippetplatform.service;

import com.codesnippet.snippetplatform.dto.CollaboratorResponse;
import com.codesnippet.snippetplatform.dto.ShareSnippetRequest;
import com.codesnippet.snippetplatform.entity.Snippet;
import com.codesnippet.snippetplatform.entity.SnippetCollaborator;
import com.codesnippet.snippetplatform.entity.User;
import com.codesnippet.snippetplatform.event.*;
import com.codesnippet.snippetplatform.repository.SnippetCollaboratorRepository;
import com.codesnippet.snippetplatform.repository.SnippetRepository;
import com.codesnippet.snippetplatform.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class CollaborationService {

    @Autowired
    private SnippetCollaboratorRepository collaboratorRepository;

    @Autowired
    private SnippetRepository snippetRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private KafkaProducerService kafkaProducerService;

    public CollaboratorResponse shareSnippet(UUID snippetId, ShareSnippetRequest request, UUID ownerId) {

        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));

        if (!snippet.getOwnerId().equals(ownerId)) {
            throw new RuntimeException("Only the owner can share this snippet");
        }

        User sharingWith = userRepository.findByUsername(request.getUsername())
            .orElseThrow(() -> new RuntimeException("User not found: " + request.getUsername()));

        if (collaboratorRepository.existsBySnippetIdAndUserId(snippetId, sharingWith.getId())) {
            throw new RuntimeException("Snippet already shared with this user");
        }

        SnippetCollaborator collaborator = new SnippetCollaborator();
        collaborator.setSnippetId(snippetId);
        collaborator.setUserId(sharingWith.getId());
        collaborator.setPermission(request.getPermission());

        SnippetCollaborator saved = collaboratorRepository.save(collaborator);

        CollaboratorAddedEvent event = new CollaboratorAddedEvent(ownerId, LocalDateTime.now(), snippetId, sharingWith.getId(), request.getPermission());
        kafkaProducerService.publishCollaboratorAddedEvent(event);

        return toResponse(saved, sharingWith.getUsername());
    }


    public List<CollaboratorResponse> getCollaborators(UUID snippetId, UUID userId) {

        checkAccess(snippetId, userId);

        List<SnippetCollaborator> collaborators = collaboratorRepository.findBySnippetId(snippetId);

        return collaborators.stream()
            .map(c -> {
                User user = userRepository.findById(c.getUserId())
                    .orElseThrow(() -> new RuntimeException("User not found"));
                return toResponse(c, user.getUsername());
            })
            .collect(Collectors.toList());
    }



    public CollaboratorResponse updatePermission(UUID snippetId, UUID collaboratorUserId,
                                                 SnippetCollaborator.Permission newPermission,
                                                 UUID ownerId) {

        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));

        if (!snippet.getOwnerId().equals(ownerId)) {
            throw new RuntimeException("Only the owner can update permissions");
        }
        SnippetCollaborator collaborator = collaboratorRepository.findBySnippetIdAndUserId(snippetId, collaboratorUserId)
            .orElseThrow(() -> new RuntimeException("Collaboration not found"));

        SnippetCollaborator.Permission oldPermission = collaborator.getPermission();
        collaborator.setPermission(newPermission);
        SnippetCollaborator updated = collaboratorRepository.save(collaborator);
        CollaboratorPermissionChangedEvent event = new CollaboratorPermissionChangedEvent(ownerId, LocalDateTime.now(), snippetId, collaboratorUserId, oldPermission, newPermission);
        kafkaProducerService.publishCollaboratorPermissionChangedEvent(event);

        User user = userRepository.findById(collaboratorUserId)
            .orElseThrow(() -> new RuntimeException("User not found"));

        return toResponse(updated, user.getUsername());
    }


    @Transactional
    public void removeCollaborator(UUID snippetId, UUID collaboratorUserId, UUID ownerId) {

        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));

        if (!snippet.getOwnerId().equals(ownerId)) {
            throw new RuntimeException("Only the owner can remove collaborators");
        }

        SnippetCollaborator collaborator = collaboratorRepository.findBySnippetIdAndUserId(snippetId, collaboratorUserId)
            .orElseThrow(() -> new RuntimeException("Collaboration not found"));

        CollaboratorRemovedEvent event = new CollaboratorRemovedEvent(ownerId, LocalDateTime.now(), snippetId, collaboratorUserId);
        kafkaProducerService.publishCollaboratorRemovedEvent(event);

        collaboratorRepository.delete(collaborator);
    }

    public void checkAccess(UUID snippetId, UUID userId) {
        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));

        if (snippet.getOwnerId().equals(userId)) {
            return;
        }
        if (!collaboratorRepository.existsBySnippetIdAndUserId(snippetId, userId)) {
            throw new RuntimeException("You don't have access to this snippet");
        }
    }

    public void checkEditPermission(UUID snippetId, UUID userId) {
        Snippet snippet = snippetRepository.findById(snippetId)
            .orElseThrow(() -> new RuntimeException("Snippet not found"));

        if (snippet.getOwnerId().equals(userId)) {
            return;
        }

        SnippetCollaborator collaborator = collaboratorRepository.findBySnippetIdAndUserId(snippetId, userId)
            .orElseThrow(() -> new RuntimeException("You don't have access to this snippet"));

        if (collaborator.getPermission() == SnippetCollaborator.Permission.VIEWER) {
            throw new RuntimeException("You only have view permission for this snippet");
        }
    }

    private CollaboratorResponse toResponse(SnippetCollaborator collaborator, String username) {
        return new CollaboratorResponse(
            collaborator.getId(),
            collaborator.getUserId(),
            username,
            collaborator.getPermission(),
            collaborator.getSharedAt()
        );
    }

}