package com.codesnippet.snippetplatform.consumer;

import com.codesnippet.snippetplatform.entity.EventHistory;
import com.codesnippet.snippetplatform.event.*;
import com.codesnippet.snippetplatform.repository.EventHistoryRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class EventHistoryConsumer {

    private static final Logger log = LoggerFactory.getLogger(EventHistoryConsumer.class);

    @Autowired
    private EventHistoryRepository eventHistoryRepository;

    @Autowired
    private ObjectMapper objectMapper;

    @KafkaListener(topics = "snippet-events", groupId = "event-history-group")
    public void consumeEvent(ConsumerRecord<String, String> record) {
        try {
            String message = record.value();
            log.info("Received event: {}", message);

            JsonNode jsonNode = objectMapper.readTree(message);
            String eventType = determineEventType(jsonNode);

            UUID userId = UUID.fromString(jsonNode.get("userId").asText());
            JsonNode timestampNode = jsonNode.get("timestamp");
            LocalDateTime timestamp;
            if (timestampNode.isArray()) {
                timestamp = LocalDateTime.of(
                    timestampNode.get(0).asInt(),
                    timestampNode.get(1).asInt(),
                    timestampNode.get(2).asInt(),
                    timestampNode.get(3).asInt(),
                    timestampNode.get(4).asInt(),
                    timestampNode.get(5).asInt(),
                    timestampNode.get(6).asInt());
            } else {
                timestamp = LocalDateTime.parse(timestampNode.asText());
            }

            UUID snippetId = null;
            if (jsonNode.has("snippetId")) {
                snippetId = UUID.fromString(jsonNode.get("snippetId").asText());
            }

            EventHistory history = new EventHistory();
            history.setEventType(eventType);
            history.setEventData(message);
            history.setTimestamp(timestamp);
            history.setUserId(userId);
            history.setSnippetId(snippetId);
            eventHistoryRepository.save(history);

        } catch (Exception e) {
            log.error("Error processing event: {}", e.getMessage(), e);
        }
    }

    private String determineEventType(JsonNode jsonNode) {

        if (jsonNode.has("content") && jsonNode.has("language")) {
            if (jsonNode.has("version")) {
                return "SnippetEditedEvent";
            }
            return "SnippetCreatedEvent";
        }

        if (jsonNode.has("snippetId") && !jsonNode.has("content")) {
            if (jsonNode.has("collaboratorUserId")) {
                if (jsonNode.has("oldPermission")) {
                    return "CollaboratorPermissionChangedEvent";
                }
                if (jsonNode.has("permission")) {
                    return "CollaboratorAddedEvent";
                }
                return "CollaboratorRemovedEvent";
            }

            return "SnippetDeletedEvent";
        }

        return "UnknownEvent";
    }

}