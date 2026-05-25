package com.microservices.service_main.integration.ia.client;

import com.microservices.service_main.integration.ia.dto.AiSummarizeRequest;
import com.microservices.service_main.integration.ia.dto.AiSummarizeResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;

/**
 * Client HTTP vers {@code service-ia} utilisant {@link RestClient} avec
 * Spring Cloud LoadBalancer (résolution Eureka automatique).
 *
 * <p>Toutes les requêtes passent par {@code http://service-ia} — Eureka résout
 * le nom de service vers l'IP/port réel du conteneur service-ia.</p>
 */
@Slf4j
@Component
public class ServiceIaRestClient {

    private final RestClient restClient;

    public ServiceIaRestClient(
            @LoadBalanced RestClient.Builder builder,
            @Value("${services.ia.url}") String serviceIaUrl
    ) {
        this.restClient = builder.baseUrl(serviceIaUrl).build();
        log.info("[RestClient] ServiceIaRestClient configuré sur {}", serviceIaUrl);
    }

    /**
     * Appel synchrone : POST /api/v1/ai/deepseek
     * Génère un résumé et retourne la réponse immédiatement.
     */
    public AiSummarizeResponse summarize(AiSummarizeRequest request) {
        log.info("[RestClient→IA] POST /api/v1/ai/deepseek — {} chars", request.text().length());

        AiSummarizeResponse response = restClient
                .post()
                .uri("/api/v1/ai/deepseek")
                .contentType(MediaType.APPLICATION_JSON)
                .body(request)
                .retrieve()
                .body(AiSummarizeResponse.class);

        log.info("[RestClient←IA] Réponse reçue — id={}", response != null ? response.id() : "null");
        return response;
    }

    /**
     * Appel synchrone : GET /api/v1/ai/deepseek
     * Récupère tous les résumés existants.
     */
    @SuppressWarnings("unchecked")
    public List<AiSummarizeResponse> getAllSummaries() {
        log.info("[RestClient→IA] GET /api/v1/ai/deepseek");
        return restClient
                .get()
                .uri("/api/v1/ai/deepseek")
                .retrieve()
                .body(List.class);
    }

    /**
     * Appel synchrone : GET /api/v1/ai/deepseek/{id}
     * Récupère un résumé par son ID.
     */
    public AiSummarizeResponse getSummaryById(Long id) {
        log.info("[RestClient→IA] GET /api/v1/ai/deepseek/{}", id);
        return restClient
                .get()
                .uri("/api/v1/ai/deepseek/{id}", id)
                .retrieve()
                .body(AiSummarizeResponse.class);
    }
}

