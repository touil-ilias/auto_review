package com.autoreview.autoreview.controller;

import com.autoreview.autoreview.dto.NotificationResponse;
import com.autoreview.autoreview.service.NotificationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notifications")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    // Restituisce tutte le notifiche dell'utente loggato
    @GetMapping
    public List<NotificationResponse> getMine(Authentication authentication) {
        return notificationService.getMine(authentication.getName());
    }

    // Segna una notifica come letta (seen = true)
    // Passa anche authentication.getName() così il Service può verificare che la notifica appartenga davvero all'utente
    @PutMapping("/{id}/seen")
    public NotificationResponse markSeen(@PathVariable Long id, Authentication authentication) {
        return notificationService.markSeen(id, authentication.getName());
    }
}