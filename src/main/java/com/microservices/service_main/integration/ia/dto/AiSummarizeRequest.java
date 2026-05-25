package com.microservices.service_main.integration.ia.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "Requête de résumé IA")
public record AiSummarizeRequest(

        @NotBlank(message = "Le texte ne peut pas être vide")
        @Size(min = 10, max = 5000, message = "Le texte doit contenir entre 10 et 5000 caractères")
        @Schema(description = "Texte à résumer", example = "Spring Boot est un framework Java open-source...")
        String text
) {}

