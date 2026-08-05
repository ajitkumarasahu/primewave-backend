package com.primewave.ott;

import org.springframework.boot.SpringApplication;                      // Bootstraps and launches the Spring application context
import org.springframework.boot.autoconfigure.SpringBootApplication;    // Enables auto-configuration, component scanning, and config properties
import org.springframework.scheduling.annotation.EnableScheduling;

/** Entry point for the PrimeWave backend Spring Boot application. */
@SpringBootApplication
@EnableScheduling   // ← add this
public class PrimewaveBackendApplication {

	/** Starts the embedded server and Spring application context. */
	public static void main(String[] args) {
		SpringApplication.run(PrimewaveBackendApplication.class, args);
	}

}