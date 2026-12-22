package com.autoreview.autoreview;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AutoreviewApplication {

	// Punto di ingresso dell'applicazione: avvia il contesto Spring e il server integrato (Tomcat)
	public static void main(String[] args) {
		SpringApplication.run(AutoreviewApplication.class, args);
	}

}
