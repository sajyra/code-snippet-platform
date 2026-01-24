package com.codesnippet.snippetplatform.dto;

import com.codesnippet.snippetplatform.entity.SnippetCollaborator;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class CollaboratorResponse {

    private UUID id;
    private UUID userId;
    private String username;
    private SnippetCollaborator.Permission permission;
    private LocalDateTime sharedAt;

}