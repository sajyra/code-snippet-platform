package com.codesnippet.snippetplatform.repository;

import com.codesnippet.snippetplatform.entity.Snippet;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface SnippetRepository extends JpaRepository<Snippet, UUID> {
    List<Snippet> findByOwnerId(UUID ownerId);
}
