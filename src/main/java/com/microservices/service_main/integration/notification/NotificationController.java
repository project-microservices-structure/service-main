package com.microservices.service_main.integration.notification;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("${api.prefix}/main/notifications")
@RequiredArgsConstructor
@Tag(name = "service-main → service-notification", description = "Envoi de notifications via Kafka (EMAIL, SMS, TELEGRAM, WHATSAPP)")
public class NotificationController {

    private final NotificationProducer notificationProducer;

    // ─────────────────────────────────────────────────────────────────────────
    // Générique (type dans le body)
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping
    @Operation(
            summary = "Notification générique",
            description = "Le champ **type** détermine le canal : `EMAIL`, `SMS`, `TELEGRAM`, `WHATSAPP`.",
            responses = {
                    @ApiResponse(responseCode = "202", description = "Mis en file Kafka"),
                    @ApiResponse(responseCode = "400", description = "Données invalides",
                            content = @Content(schema = @Schema(implementation = Map.class)))
            }
    )
    public ResponseEntity<Map<String, String>> send(@Valid @RequestBody NotificationEmailEvent event) {
        notificationProducer.send(event);
        return ResponseEntity.accepted().body(Map.of(
                "status", "QUEUED",
                "type",   event.type(),
                "to",     event.to() != null ? event.to() : "",
                "message", "Notification mise en file d'attente Kafka"
        ));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Raccourcis EMAIL
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/email")
    @Operation(summary = "Email complet", description = "Publie un événement EMAIL sur Kafka.")
    public ResponseEntity<Map<String, String>> sendEmail(@Valid @RequestBody NotificationEmailEvent event) {
        notificationProducer.send(event);
        return ResponseEntity.accepted().body(Map.of(
                "status", "QUEUED", "type", "EMAIL", "to", event.to() != null ? event.to() : ""
        ));
    }

    @PostMapping("/email/quick")
    @Operation(summary = "Email rapide (query params)")
    public ResponseEntity<Map<String, String>> sendQuickEmail(
            @RequestParam String to,
            @RequestParam String subject,
            @RequestParam String message
    ) {
        notificationProducer.sendEmailNotification(to, subject, message);
        return ResponseEntity.accepted().body(Map.of("status", "QUEUED", "type", "EMAIL", "to", to));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Raccourcis SMS
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/sms/quick")
    @Operation(summary = "SMS rapide (stub Twilio)")
    public ResponseEntity<Map<String, String>> sendQuickSms(
            @RequestParam String phoneNumber,
            @RequestParam String message
    ) {
        notificationProducer.sendSmsNotification(phoneNumber, message);
        return ResponseEntity.accepted().body(Map.of("status", "QUEUED", "type", "SMS", "to", phoneNumber));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Raccourcis TELEGRAM
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/telegram/quick")
    @Operation(summary = "Telegram rapide (stub)", description = "Publie un événement TELEGRAM sur Kafka.")
    public ResponseEntity<Map<String, String>> sendQuickTelegram(
            @RequestParam String chatId,
            @RequestParam String message
    ) {
        notificationProducer.send(NotificationEmailEvent.telegram(chatId, message));
        return ResponseEntity.accepted().body(Map.of("status", "QUEUED", "type", "TELEGRAM", "chatId", chatId));
    }

    // ─────────────────────────────────────────────────────────────────────────
    // Raccourcis WHATSAPP
    // ─────────────────────────────────────────────────────────────────────────

    @PostMapping("/whatsapp/quick")
    @Operation(summary = "WhatsApp rapide (stub Meta API)", description = "Publie un événement WHATSAPP sur Kafka.")
    public ResponseEntity<Map<String, String>> sendQuickWhatsApp(
            @RequestParam String phoneNumber,
            @RequestParam String message
    ) {
        notificationProducer.send(NotificationEmailEvent.whatsapp(phoneNumber, message));
        return ResponseEntity.accepted().body(Map.of("status", "QUEUED", "type", "WHATSAPP", "to", phoneNumber));
    }
}
