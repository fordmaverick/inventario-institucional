package com.example.inventario_institucional;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

@SpringBootApplication
public class InventarioInstitucionalApplication {

	public static void main(String[] args) {
		SpringApplication.run(InventarioInstitucionalApplication.class, args);
	}

	@Bean
	public CommandLineRunner generarHash(PasswordEncoder encoder) {
		return args -> {
			System.out.println("=========================================================");
			System.out.println("TU HASH EXACTO ES: " + encoder.encode("Admin123!"));
			System.out.println("=========================================================");
		};
	}

}