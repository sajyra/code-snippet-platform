package com.codesnippet.snippetplatform.repository;

import com.codesnippet.snippetplatform.entity.EventHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface EventHistoryRepository extends JpaRepository<EventHistory, UUID> {
    List<EventHistory> findBySnippetIdOrderByTimestampAsc(UUID snippetId);
}