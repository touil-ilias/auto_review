package com.autoreview.autoreview.external;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import java.util.List;
import java.util.Map;

@Component
public class BrevoClient {

    private final RestTemplate restTemplate;

    // Legge chiave API e indirizzo mittente dalla configurazione / variabile d'ambiente (non hardcoded)
    @Value("${brevo.api-key}")
    private String apiKey;

    @Value("${brevo.sender-email}")
    private String senderEmail;

    public BrevoClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Invia un'email HTML di benvenuto al nuovo utente tramite l'API REST di Brevo
    public void sendWelcomeEmail(String to, String name) {
        // Imposta la chiave API richiesta da Brevo e il formato JSON
        HttpHeaders headers = new HttpHeaders();
        headers.set("api-key", apiKey);
        headers.setContentType(MediaType.APPLICATION_JSON);

        // Costruisce in modo snello il payload JSON richiesto da Brevo senza creare DTO dedicati
        Map<String, Object> body = Map.of(
                "sender", Map.of("name", "AutoReview", "email", senderEmail),
                "to", List.of(Map.of("email", to, "name", name)),
                "subject", "Benvenuto su AutoReview",
                "htmlContent", "<p>Ciao " + name + ", grazie per esserti registrato su AutoReview!</p>");

        try {
            // Invia la richiesta HTTP POST impacchettando body e header in HttpEntity
            restTemplate.postForEntity("https://api.brevo.com/v3/smtp/email",
                    new HttpEntity<>(body, headers), String.class);
        } catch (RestClientException e) {
            // Se Brevo fallisce o va in timeout, non blocca la registrazione dell'utente nel DB
            System.out.println("Errore Brevo: " + e.getMessage());
        }
    }
}