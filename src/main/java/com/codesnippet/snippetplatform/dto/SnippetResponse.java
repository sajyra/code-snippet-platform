package com.codesnippet.snippetplatform.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.UUID;

@Data
@AllArgsConstructor
public class SnippetResponse {

    private UUID id;
    private String title;
    private String content;
    private String language;
    private UUID ownerId;
    private Integer currentVersion;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

}
