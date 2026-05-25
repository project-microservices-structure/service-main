package com.microservices.service_main.integration.ia.dto;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "Réponse du résumé IA (depuis service-ia)")
public record AiSummarizeResponse(

        @Schema(description = "ID du résumé en base")
        Long id,

        @Schema(description = "Texte original soumis")
        String originalText,

        @Schema(description = "Résumé généré par l'IA")
        String summary,

        @Schema(description = "Date de création")
        LocalDateTime createdAt
) {}

