package com.microservices.service_main.integration.notification;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    @Value("${notification.kafka.topics.email:notification.email}")
    private String emailTopic;

    /**
     * Envoie une notification email via Kafka.
     *
     * @param to      Destinataire email
     * @param subject Sujet
     * @param message Corps du message
     */
    public void sendEmailNotification(String to, String subject, String message) {
        send(NotificationEmailEvent.email(to, subject, message));
    }

    /**
     * Envoie une notification SMS via Kafka.
     *
     * @param phoneNumber Numéro de téléphone
     * @param message     Corps du SMS
     */
    public void sendSmsNotification(String phoneNumber, String message) {
        send(NotificationEmailEvent.sms(phoneNumber, message));
    }

    /**
     * Envoie un événement de notification personnalisé.
     */
    public void send(NotificationEmailEvent event) {
        try {
            String payload = objectMapper.writeValueAsString(event);
            kafkaTemplate.send(emailTopic, event.to(), payload);
            log.info("[Kafka→NOTIF] {} envoyé vers {} sur {}", event.type(), event.to(), emailTopic);
        } catch (Exception e) {
            log.error("[Kafka→NOTIF] Erreur envoi notification : {}", e.getMessage(), e);
            throw new RuntimeException("Impossible d'envoyer la notification Kafka : " + e.getMessage(), e);
        }
    }

    /**
     * Méthode de compatibilité — payload JSON brut (legacy).
     *
     * @deprecated Utiliser {@link #sendEmailNotification(String, String, String)} à la place
     */
    @Deprecated(since = "1.1", forRemoval = true)
    public void sendEmailNotification(String payload) {
        kafkaTemplate.send(emailTopic, payload);
    }
}