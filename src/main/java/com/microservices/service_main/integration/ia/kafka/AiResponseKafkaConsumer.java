package com.microservices.service_main.integration.ia.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Consomme les réponses de résumé IA depuis le topic {@code ai.summarize.response}.
 *
 * <p>Les réponses sont stockées en mémoire (ConcurrentHashMap) et peuvent être
 * récupérées via {@link #getResponse(String)}. En production, remplacer par
 * Redis ou une base de données.</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AiResponseKafkaConsumer {

    /** Cache en mémoire requestId → réponse. Remplacer par Redis en production. */
    private final Map<String, AiSummarizeResponseEvent> responseCache = new ConcurrentHashMap<>();

    private final ObjectMapper objectMapper;

    @KafkaListener(
            topics = "${ai.kafka.topics.response}",
            groupId = "${spring.kafka.consumer.group-id}"
    )
    public void consumeResponse(String message) {
        log.info("[Kafka←IA] Réponse reçue sur ai.summarize.response");
        try {
            AiSummarizeResponseEvent event = objectMapper.readValue(message, AiSummarizeResponseEvent.class);

            if (event.error() != null) {
                log.warn("[Kafka←IA] Erreur reçue pour requestId={}: {}", event.requestId(), event.error());
            } else {
                log.info("[Kafka←IA] Résumé reçu pour requestId={}", event.requestId());
            }

            responseCache.put(event.requestId(), event);

        } catch (Exception e) {
            log.error("[Kafka←IA] Erreur désérialisation réponse : {}", e.getMessage(), e);
        }
    }

    /**
     * Récupère la réponse Kafka pour un requestId donné.
     *
     * @param requestId UUID de la demande originale
     * @return la réponse ou {@code null} si pas encore disponible
     */
    public AiSummarizeResponseEvent getResponse(String requestId) {
        return responseCache.get(requestId);
    }

    /** Nombre de réponses en cache. */
    public int cacheSize() {
        return responseCache.size();
    }
}

