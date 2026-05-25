package com.microservices.service_main.integration.ia.kafka;

import java.time.LocalDateTime;

/**
 * Événement reçu par service-main depuis service-ia via Kafka.
 *
 * @param requestId   Identifiant de la demande d'origine
 * @param summary     Résumé généré (null si erreur)
 * @param error       Message d'erreur (null si succès)
 * @param processedAt Date/heure de traitement
 */
public record AiSummarizeResponseEvent(
        String requestId,
        String summary,
        String error,
        LocalDateTime processedAt
) {}

