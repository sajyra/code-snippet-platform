package com.codesnippet.snippetplatform.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "snippet_collaborators")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class SnippetCollaborator {

    @Id
    private UUID id;

    @Column(nullable = false)
    private UUID snippetId;

    @Column(nullable = false)
    private UUID userId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Permission permission;

    @Column(updatable = false)
    private LocalDateTime sharedAt;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID();
        }
        sharedAt = LocalDateTime.now();
    }

    public enum Permission {
        OWNER,
        EDITOR,
        VIEWER
    }

}