package com.autoreview.autoreview.service;

import com.autoreview.autoreview.dto.NotificationResponse;
import com.autoreview.autoreview.model.Notification;
import com.autoreview.autoreview.model.User;
import com.autoreview.autoreview.repository.NotificationRepository;
import com.autoreview.autoreview.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;

    public NotificationService(NotificationRepository notificationRepository, UserRepository userRepository) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
    }

    // Recupera tutte le notifiche dell'utente loggato e le converte in DTO NotificationResponse
    // Chiamato da GET /api/notifications in NotificationController
    public List<NotificationResponse> getMine(String email) {
        User user = userRepository.findByEmail(email).orElseThrow();
        List<Notification> notifications = notificationRepository.findByUserId(user.getId());
        List<NotificationResponse> result = new ArrayList<>();
        for (Notification notification : notifications) {
            result.add(toResponse(notification));
        }
        return result;
    }

    // Segna una notifica come letta (seen = true) solo se appartiene davvero all'utente loggato
    // Chiamato da PUT /api/notifications/{id}/seen in NotificationController
    public NotificationResponse markSeen(Long id, String email) {
        Notification notification = notificationRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Notifica non trovata"));

        // Controllo di proprietà: se la notifica non è dell'utente loggato lancia lo stesso errore "Notifica non trovata"
        if (!notification.getUser().getEmail().equals(email)) {
            throw new NoSuchElementException("Notifica non trovata");
        }

        notification.setSeen(true);
        return toResponse(notificationRepository.save(notification));
    }

    // Metodo privato di mapping: espone solo id, messaggio e stato seen (nasconde l'entità User)
    private NotificationResponse toResponse(Notification notification) {
        return new NotificationResponse(notification.getId(), notification.getMessage(), notification.isSeen());
    }
}