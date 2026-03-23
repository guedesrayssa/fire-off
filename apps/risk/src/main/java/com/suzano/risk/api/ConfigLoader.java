package com.suzano.risk.api;

import java.io.InputStream;
import java.io.IOException;
import java.util.Properties;

/**
 * Carregador de configuracoes do modulo de risco.
 * <p>
 * Responsavel por carregar e disponibilizar as configuracoes do arquivo
 * config.properties, incluindo chaves de API para servicos externos.
 * </p>
 * <p>
 * O arquivo config.properties deve estar no classpath e conter:
 * <ul>
 *   <li>openweather.api.key - Chave da API OpenWeather</li>
 * </ul>
 * </p>
 *
 * @author Grupo 04
 * @version 0.4
 * @since Sprint 4
 */
public class ConfigLoader {
    private static final Properties properties = new Properties();

    static {
        try {
            InputStream input = ConfigLoader.class.getClassLoader().getResourceAsStream("config.properties");

            if (input == null) {
                throw new RuntimeException("config.properties não encontrado");
            }

            properties.load(input);

        } catch (IOException e) {
            throw new RuntimeException("Erro ao carregar o config.properties", e);
        }
    }

    /**
     * Retorna a chave da API do OpenWeather.
     *
     * @return chave da API configurada em config.properties
     */
    public static String getOpenWeatherApiKey() {
        return properties.getProperty("openweather.api.key");
    }
}
