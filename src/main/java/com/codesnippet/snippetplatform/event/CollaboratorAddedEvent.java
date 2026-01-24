package com.codesnippet.snippetplatform.event;

import com.codesnippet.snippetplatform.entity.SnippetCollaborator;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class CollaboratorAddedEvent extends BaseEvent {

    private UUID snippetId;
    private UUID collaboratorUserId;
    private SnippetCollaborator.Permission permission;

    public CollaboratorAddedEvent(UUID userId, LocalDateTime timestamp, UUID snippetId, UUID collaboratorUserId,
                                  SnippetCollaborator.Permission permission) {
        super(userId, timestamp);
        this.snippetId = snippetId;
        this.collaboratorUserId = collaboratorUserId;
        this.permission = permission;
    }

}