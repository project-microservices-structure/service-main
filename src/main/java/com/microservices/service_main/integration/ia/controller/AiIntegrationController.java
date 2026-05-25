package com.microservices.service_main.integration.ia.controller;

import com.microservices.service_main.integration.ia.client.ServiceIaRestClient;
import com.microservices.service_main.integration.ia.dto.AiSummarizeRequest;
import com.microservices.service_main.integration.ia.dto.AiSummarizeResponse;
import com.microservices.service_main.integration.ia.kafka.AiResponseKafkaConsumer;
import com.microservices.service_main.integration.ia.kafka.AiSummarizeResponseEvent;
import com.microservices.service_main.integration.ia.kafka.ServiceIaKafkaProducer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("${api.prefix}/main/ai")
@RequiredArgsConstructor
@Tag(name = "service-main → service-ia", description = "Communication entre service-main et service-ia via RestClient et Kafka")
public class AiIntegrationController {

    private final ServiceIaRestClient serviceIaRestClient;
    private final ServiceIaKafkaProducer serviceIaKafkaProducer;
    private final AiResponseKafkaConsumer aiResponseKafkaConsumer;

    // ─────────────────────────────────────────────────────────────────────────
    // REST CLIENT (synchrone)
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/rest/summarize")
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
            summary = "Résumer un texte via RestClient (synchrone)",
            description = """
                    Appel HTTP synchrone vers service-ia (via Eureka LoadBalancer).
                    La réponse contient le résumé généré immédiatement.
                    """,
            responses = {
                    @ApiResponse(responseCode = "201", description = "Résumé généré",
                            content = @Content(schema = @Schema(implementation = AiSummarizeResponse.class))),
                    @ApiResponse(responseCode = "503", description = "service-ia indisponible")
            }
    )
    public AiSummarizeResponse summarizeViaRest(@Valid @RequestBody AiSummarizeRequest request) {
        return serviceIaRestClient.summarize(request);
    }

    @GetMapping("/rest/summaries")
    @Operation(
            summary = "Lister tous les résumés via RestClient",
            description = "Récupère tous les résumés stockés dans service-ia via appel HTTP."
    )
    public List<AiSummarizeResponse> getAllSummariesViaRest() {
        return serviceIaRestClient.getAllSummaries();
    }

    @GetMapping("/rest/summaries/{id}")
    @Operation(
            summary = "Obtenir un résumé par ID via RestClient",
            description = "Appel HTTP vers service-ia pour récupérer un résumé spécifique."
    )
    public AiSummarizeResponse getSummaryByIdViaRest(
            @Parameter(description = "ID du résumé", required = true)
            @PathVariable Long id
    ) {
        return serviceIaRestClient.getSummaryById(id);
    }

    // ─────────────────────────────────────────────────────────────────────────
    // KAFKA (asynchrone)
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/kafka/summarize")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(
            summary = "Résumer un texte via Kafka (asynchrone)",
            description = """
                    Envoie un message sur le topic **ai.summarize.request**.
                    service-ia consomme le message, génère le résumé et publie la réponse
                    sur **ai.summarize.response** (consommée par ce service).
                    
                    La réponse retournée contient le **requestId** à utiliser pour
                    récupérer le résultat via `GET /kafka/result/{requestId}`.
                    """,
            responses = {
                    @ApiResponse(responseCode = "202", description = "Demande acceptée et mise en file Kafka")
            }
    )
    public ResponseEntity<Map<String, String>> summarizeViaKafka(@Valid @RequestBody AiSummarizeRequest request) {
        String requestId = serviceIaKafkaProducer.sendSummarizeRequest(request.text());
        return ResponseEntity.accepted().body(Map.of(
                "requestId", requestId,
                "status", "PENDING",
                "message", "Demande envoyée. Récupérez le résultat avec GET /kafka/result/" + requestId
        ));
    }

    @GetMapping("/kafka/result/{requestId}")
    @Operation(
            summary = "Récupérer le résultat d'une demande Kafka",
            description = """
                    Interroge le cache local pour la réponse du requestId donné.
                    Retourne 202 PENDING si le résumé n'est pas encore disponible.
                    """
    )
    public ResponseEntity<?> getKafkaResult(
            @Parameter(description = "requestId retourné par POST /kafka/summarize", required = true)
            @PathVariable String requestId
    ) {
        AiSummarizeResponseEvent response = aiResponseKafkaConsumer.getResponse(requestId);

        if (response == null) {
            return ResponseEntity.accepted().body(Map.of(
                    "requestId", requestId,
                    "status", "PENDING",
                    "message", "Résumé pas encore disponible, réessayez dans quelques secondes"
            ));
        }

        if (response.error() != null) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(Map.of(
                    "requestId", requestId,
                    "status", "ERROR",
                    "error", response.error()
            ));
        }

        return ResponseEntity.ok(Map.of(
                "requestId", requestId,
                "status", "DONE",
                "summary", response.summary(),
                "processedAt", response.processedAt().toString()
        ));
    }
}

