package com.codesnippet.snippetplatform.service;

import com.codesnippet.snippetplatform.event.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class KafkaProducerService {

    @Autowired
    private KafkaTemplate<String, Object> kafkaTemplate;

    private static final Logger log = LoggerFactory.getLogger(KafkaProducerService.class);
    private static final String TOPIC = "snippet-events";

    public void publishSnippetCreatedEvent(SnippetCreatedEvent event) {
        log.info("Publishing SnippetCreatedEvent for snippet: {}", event.getSnippetId());
        kafkaTemplate.send(TOPIC, event.getSnippetId().toString(), event);
    }

    public void publishSnippetEditedEvent(SnippetEditedEvent event) {
        log.info("Publishing SnippetEditedEvent for snippet: {}", event.getSnippetId());
        kafkaTemplate.send(TOPIC, event.getSnippetId().toString(), event);
    }

    public void publishSnippetDeletedEvent(SnippetDeletedEvent event) {
        log.info("Publishing SnippetDeletedEvent for snippet: {}", event.getSnippetId());
        kafkaTemplate.send(TOPIC, event.getSnippetId().toString(), event);
    }

    public void publishCollaboratorAddedEvent(CollaboratorAddedEvent event) {
        log.info("Publishing CollaboratorAddedEvent for snippet: {}", event.getSnippetId());
        kafkaTemplate.send(TOPIC, event.getSnippetId().toString(), event);
    }

    public void publishCollaboratorRemovedEvent(CollaboratorRemovedEvent event) {
        log.info("Publishing CollaboratorRemovedEvent for snippet: {}", event.getSnippetId());
        kafkaTemplate.send(TOPIC, event.getSnippetId().toString(), event);
    }

    public void publishCollaboratorPermissionChangedEvent(CollaboratorPermissionChangedEvent event) {
        log.info("Publishing CollaboratorPermissionChangedEvent for snippet: {}", event.getSnippetId());
        kafkaTemplate.send(TOPIC, event.getSnippetId().toString(), event);
    }

}