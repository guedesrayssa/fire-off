package com.suzano.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

/**
 * Configuracao para habilitar processamento assincrono no Spring.
 */
@Configuration
@EnableAsync
public class AsyncConfig {
}
