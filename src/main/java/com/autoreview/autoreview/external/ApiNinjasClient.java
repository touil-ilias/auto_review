package com.autoreview.autoreview.external;

import com.autoreview.autoreview.dto.CarSpecs;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class ApiNinjasClient {

    private final RestTemplate restTemplate;

    // Legge la chiave API dalla configurazione / variabile d'ambiente (non hardcoded)
    @Value("${api-ninjas.key}")
    private String apiKey;

    public ApiNinjasClient(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    // Chiama l'API esterna API Ninjas per recuperare il tipo di carburante di marca e modello
    public String getFuelType(String make, String model) {
        // Imposta la chiave richiesta nell'header HTTP X-Api-Key
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Api-Key", apiKey);
        HttpEntity<Void> entity = new HttpEntity<>(headers);

        // URL con segnaposto {make} e {model} codificati automaticamente da RestTemplate
        String url = "https://api.api-ninjas.com/v1/cars?make={make}&model={model}";

        try {
            // Usa exchange() perché deve inviare gli header personalizzati in una richiesta GET
            ResponseEntity<CarSpecs[]> response =
                    restTemplate.exchange(url, HttpMethod.GET, entity, CarSpecs[].class, make, model);
            CarSpecs[] specs = response.getBody();
            if (specs != null && specs.length > 0) {
                return specs[0].fuel_type();
            }
        } catch (RestClientException e) {
            // Se l'API esterna fallisce o non risponde, non blocca il salvataggio dell'auto
            System.out.println("Errore API Ninjas: " + e.getMessage());
        }
        return null;
    }
}