package com.bigtech.contentplatform.event;

import com.bigtech.contentplatform.config.AppProperties;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

@Component
public class PlatformEventPublisher {
    private static final Logger log = LoggerFactory.getLogger(PlatformEventPublisher.class);

    private final AppProperties appProperties;
    private final ObjectMapper objectMapper;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public PlatformEventPublisher(AppProperties appProperties,
                                  ObjectMapper objectMapper,
                                  KafkaTemplate<String, String> kafkaTemplate) {
        this.appProperties = appProperties;
        this.objectMapper = objectMapper;
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishContentChanged(Long contentId, String action) {
        Map<String, Object> payload = basePayload("CONTENT_" + action);
        payload.put("contentId", contentId);
        send(appProperties.getKafka().getContentTopic(), String.valueOf(contentId), payload);
    }

    public void publishInteractionChanged(Long contentId, Long userId, String type, boolean active) {
        Map<String, Object> payload = basePayload("INTERACTION_CHANGED");
        payload.put("contentId", contentId);
        payload.put("userId", userId);
        payload.put("interactionType", type);
        payload.put("active", active);
        send(appProperties.getKafka().getInteractionTopic(), String.valueOf(contentId), payload);
    }

    private Map<String, Object> basePayload(String eventType) {
        Map<String, Object> payload = new HashMap<String, Object>();
        payload.put("eventType", eventType);
        payload.put("occurredAt", Instant.now().toString());
        return payload;
    }

    private void send(String topic, String key, Map<String, Object> payload) {
        if (!appProperties.getKafka().isEnabled()) {
            log.info("Kafka disabled, event skipped: {}", payload);
            return;
        }
        try {
            kafkaTemplate.send(topic, key, objectMapper.writeValueAsString(payload));
        } catch (JsonProcessingException exception) {
            log.warn("Serialize event failed: {}", payload, exception);
        } catch (RuntimeException exception) {
            log.warn("Send event failed: {}", payload, exception);
        }
    }
}

