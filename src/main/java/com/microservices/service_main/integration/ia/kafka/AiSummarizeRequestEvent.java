package com.microservices.service_main.integration.ia.kafka;

/**
 * Événement envoyé par service-main vers service-ia via Kafka.
 *
 * @param requestId Identifiant unique de la demande (UUID)
 * @param text      Texte à résumer
 */
public record AiSummarizeRequestEvent(String requestId, String text) {}

