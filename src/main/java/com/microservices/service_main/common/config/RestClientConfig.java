package com.microservices.service_main.common.config;

import org.springframework.cloud.client.loadbalancer.LoadBalanced;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/**
 * Configure un {@link RestClient.Builder} avec Spring Cloud LoadBalancer.
 * Les appels vers {@code http://service-ia} seront automatiquement résolus
 * via Eureka et équilibrés entre les instances disponibles.
 */
@Configuration
public class RestClientConfig {

    @Bean
    @LoadBalanced
    public RestClient.Builder loadBalancedRestClientBuilder() {
        return RestClient.builder();
    }
}

