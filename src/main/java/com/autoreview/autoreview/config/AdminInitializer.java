package com.autoreview.autoreview.config;

import com.autoreview.autoreview.model.Admin;
import com.autoreview.autoreview.model.Role;
import com.autoreview.autoreview.repository.UserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import java.time.LocalDate;

@Component
public class AdminInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.password}")
    private String adminPassword;

    public AdminInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        //Eseguito all'avvio: crea l'account ADMIN solo se non esiste già nel DB (idempotenza)
        if (!userRepository.existsByEmail("admin@autoreview.com")) {
            Admin admin = new Admin();
            admin.setNome("Admin");
            admin.setCognome("Sistema");
            admin.setEmail("admin@autoreview.com");
            //Cifra la password letta dalla variabile d'ambiente prima del salvataggio
            admin.setPassword(passwordEncoder.encode(adminPassword));
            admin.setRole(Role.ADMIN);
            admin.setRegistrationDate(LocalDate.now());
            userRepository.save(admin);
        }
    }
}