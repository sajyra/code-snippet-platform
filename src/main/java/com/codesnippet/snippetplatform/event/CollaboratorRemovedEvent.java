package com.codesnippet.snippetplatform.event;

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
public class CollaboratorRemovedEvent extends BaseEvent{

    private UUID snippetId;
    private UUID collaboratorUserId;

    public CollaboratorRemovedEvent(UUID userId, LocalDateTime timestamp, UUID snippetId, UUID collaboratorUserId) {
        super(userId, timestamp);
        this.snippetId = snippetId;
        this.collaboratorUserId = collaboratorUserId;
    }

}