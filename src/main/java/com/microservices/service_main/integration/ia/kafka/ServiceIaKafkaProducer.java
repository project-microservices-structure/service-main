package com.microservices.service_main.integration.ia.kafka;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Produit des demandes de résumé IA sur le topic {@code ai.summarize.request}.
 * service-ia consomme ce topic, génère le résumé et répond sur {@code ai.summarize.response}.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ServiceIaKafkaProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${ai.kafka.topics.request}")
    private String requestTopic;

    /**
     * Envoie une demande de résumé asynchrone.
     *
     * @param text Texte à résumer
     * @return requestId généré (UUID) pour suivre la réponse
     */
    public String sendSummarizeRequest(String text) {
        String requestId = UUID.randomUUID().toString();
        AiSummarizeRequestEvent event = new AiSummarizeRequestEvent(requestId, text);

        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(requestTopic, requestId, payload);
            log.info("[Kafka→IA] Demande envoyée sur {} — requestId={}", requestTopic, requestId);
        } catch (Exception e) {
            log.error("[Kafka→IA] Erreur envoi: {}", e.getMessage(), e);
            throw new RuntimeException("Impossible d'envoyer la demande Kafka: " + e.getMessage(), e);
        }

        return requestId;
    }
}

