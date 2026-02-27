package com.suzano.backend;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Aplicação principal Spring Boot.
 * <p>
 * Sistema de alocação de recursos para combate a incêndios florestais.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
@SpringBootApplication
public class Application {

    public static void main(String[] args) {
        SpringApplication.run(Application.class, args);
    }
}
