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
public class SnippetDeletedEvent extends BaseEvent {

    private UUID snippetId;
    private String title;

    public SnippetDeletedEvent(UUID userId, LocalDateTime timestamp, UUID snippetId, String title) {
        super(userId, timestamp);
        this.snippetId = snippetId;
        this.title = title;
    }

}