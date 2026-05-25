package com.microservices.service_main.integration.notification;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

/**
 * Payload envoyé sur le topic Kafka {@code notification.email}.
 * Consommé par service-notification.
 */
@Schema(description = "Événement de notification envoyé via Kafka")
public record NotificationEmailEvent(

        @NotBlank(message = "Le type de canal est obligatoire")
        @Schema(description = "Type de canal", example = "EMAIL",
                allowableValues = {"EMAIL", "SMS", "TELEGRAM", "WHATSAPP"})
        String type,

        @Email
        @Schema(description = "Destinataire (email ou numéro de téléphone)", example = "user@example.com")
        String to,

        @Schema(description = "Sujet du message (email uniquement)", example = "Bienvenue !")
        String subject,

        @NotBlank(message = "Le message ne peut pas être vide")
        @Schema(description = "Corps du message", example = "Votre compte a été créé avec succès.")
        String message,

        @Schema(description = "Numéro de téléphone (SMS/WhatsApp)", example = "+33600000000")
        String phoneNumber,

        @Schema(description = "Chat ID Telegram", example = "123456789")
        String telegramChatId
) {
    /** Constructeur simplifié pour les notifications email. */
    public static NotificationEmailEvent email(String to, String subject, String message) {
        return new NotificationEmailEvent("EMAIL", to, subject, message, null, null);
    }

    /** Constructeur simplifié pour les SMS. */
    public static NotificationEmailEvent sms(String phoneNumber, String message) {
        return new NotificationEmailEvent("SMS", phoneNumber, null, message, phoneNumber, null);
    }

    /** Constructeur simplifié pour les notifications Telegram. */
    public static NotificationEmailEvent telegram(String chatId, String message) {
        return new NotificationEmailEvent("TELEGRAM", null, null, message, null, chatId);
    }

    /** Constructeur simplifié pour les notifications WhatsApp. */
    public static NotificationEmailEvent whatsapp(String phoneNumber, String message) {
        return new NotificationEmailEvent("WHATSAPP", phoneNumber, null, message, phoneNumber, null);
    }
}
