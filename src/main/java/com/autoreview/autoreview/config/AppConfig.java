package com.autoreview.autoreview.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestTemplate;

@Configuration
public class AppConfig {
    //Registra RestTemplate nel contesto Spring per effettuare chiamate HTTP verso API esterne (API Ninjas, Brevo)
    @Bean
    public RestTemplate restTemplate() {
        return new RestTemplate();
    }
}