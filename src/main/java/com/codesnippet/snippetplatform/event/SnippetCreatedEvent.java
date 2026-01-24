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
public class SnippetCreatedEvent extends BaseEvent{
    private UUID snippetId;
    private String title;
    private String content;
    private String language;

    public SnippetCreatedEvent(UUID userId, LocalDateTime timestamp, UUID snippetId,
                               String title, String content, String language) {
        super(userId, timestamp);
        this.snippetId = snippetId;
        this.title = title;
        this.content = content;
        this.language = language;
    }
}
