package com.codesnippet.snippetplatform.repository;

import com.codesnippet.snippetplatform.entity.SnippetCollaborator;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface SnippetCollaboratorRepository extends JpaRepository<SnippetCollaborator, UUID> {

    List<SnippetCollaborator> findBySnippetId(UUID snippetId);
    Optional<SnippetCollaborator> findBySnippetIdAndUserId(UUID snippetId, UUID userId);
    boolean existsBySnippetIdAndUserId(UUID snippetId, UUID userId);
    List<SnippetCollaborator> findByUserId(UUID userId);
    void deleteBySnippetId(UUID snippetId);

}
