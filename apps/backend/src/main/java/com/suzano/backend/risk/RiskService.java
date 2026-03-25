package com.suzano.backend.risk;

import com.suzano.risk.fwi.FWICalculator;
import com.suzano.risk.model.WeatherData;
import org.json.JSONObject;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

/**
 * Servico para calculo de risco de incendio usando o Fire Weather Index (FWI).
 * <p>
 * Integra o modulo risk com o backend Spring Boot, obtendo dados meteorologicos
 * da API OpenWeather e calculando o indice FWI para uma localizacao.
 * </p>
 */
@Service
public class RiskService {

    private static final Logger log = LoggerFactory.getLogger(RiskService.class);

    private static final double DEFAULT_PREV_FFMC = 85.0;
    private static final double DEFAULT_PREV_DMC = 6.0;
    private static final double DEFAULT_PREV_DC = 15.0;

    private final String apiKey;
    private final String apiUrl;
    private final HttpClient httpClient;

    public RiskService(
            @Value("${openweather.api.key}") String apiKey,
            @Value("${openweather.api.url}") String apiUrl
    ) {
        this.apiKey = apiKey;
        this.apiUrl = apiUrl;
        this.httpClient = HttpClient.newHttpClient();
    }

    /**
     * Calcula o risco de incendio para uma coordenada geografica.
     *
     * @param latitude  latitude em graus decimais
     * @param longitude longitude em graus decimais
     * @return resultado contendo riskFactor (0-5) e level (1-5)
     */
    public RiskResult calculateRisk(double latitude, double longitude) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("OpenWeather API key nao configurada, retornando risco default");
            return new RiskResult(0.0, 1, 0.0);
        }

        try {
            WeatherData weather = fetchWeatherData(latitude, longitude);
            double fwi = FWICalculator.computeFWI(weather, DEFAULT_PREV_FFMC, DEFAULT_PREV_DMC, DEFAULT_PREV_DC);

            double riskFactor = normalizeToRiskFactor(fwi);
            int level = calculateLevel(fwi);

            log.info("FWI calculado: {} -> riskFactor: {}, level: {} para coordenadas ({}, {})",
                    fwi, riskFactor, level, latitude, longitude);

            return new RiskResult(riskFactor, level, fwi);
        } catch (Exception e) {
            log.error("Erro ao calcular risco para coordenadas ({}, {}): {}", latitude, longitude, e.getMessage());
            return new RiskResult(0.0, 1, 0.0);
        }
    }

    /**
     * Obtem dados meteorologicos da API OpenWeather.
     */
    private WeatherData fetchWeatherData(double latitude, double longitude)
            throws IOException, InterruptedException {
        String url = String.format("%s?lat=%f&lon=%f&units=metric&appid=%s",
                apiUrl, latitude, longitude, apiKey);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("OpenWeather API retornou status " + response.statusCode());
        }

        JSONObject json = new JSONObject(response.body());
        JSONObject current = json.getJSONObject("current");

        double temperature = current.getDouble("temp");
        double humidity = current.getDouble("humidity");
        double windSpeed = current.getDouble("wind_speed") * 3.6; // m/s para km/h

        double rain = 0;
        if (current.has("rain")) {
            JSONObject rainObj = current.getJSONObject("rain");
            if (rainObj.has("1h")) {
                rain = rainObj.getDouble("1h");
            }
        }

        return new WeatherData(temperature, humidity, windSpeed, rain);
    }

    /**
     * Normaliza o FWI para um riskFactor entre 0 e 5.
     * <p>
     * Escala baseada na classificacao canadense do FWI:
     * <ul>
     *   <li>0-5: Muito Baixo (0-1)</li>
     *   <li>5-10: Baixo (1-2)</li>
     *   <li>10-20: Moderado (2-3)</li>
     *   <li>20-30: Alto (3-4)</li>
     *   <li>30+: Extremo (4-5)</li>
     * </ul>
     */
    private double normalizeToRiskFactor(double fwi) {
        if (fwi <= 0) return 0.0;
        if (fwi >= 30) return 5.0;

        // Mapeamento linear por faixas
        if (fwi <= 5) {
            return fwi / 5.0;
        } else if (fwi <= 10) {
            return 1.0 + (fwi - 5) / 5.0;
        } else if (fwi <= 20) {
            return 2.0 + (fwi - 10) / 10.0;
        } else {
            return 3.0 + (fwi - 20) / 5.0;
        }
    }

    /**
     * Calcula o nivel de severidade (1-5) baseado no FWI.
     */
    private int calculateLevel(double fwi) {
        if (fwi < 5) return 1;      // Muito Baixo
        if (fwi < 10) return 2;     // Baixo
        if (fwi < 20) return 3;     // Moderado
        if (fwi < 30) return 4;     // Alto
        return 5;                    // Extremo
    }

    /**
     * Resultado do calculo de risco.
     *
     * @param riskFactor fator de risco normalizado (0-5)
     * @param level      nivel de severidade (1-5)
     * @param rawFwi     valor bruto do FWI calculado
     */
    public record RiskResult(double riskFactor, int level, double rawFwi) {}
}
