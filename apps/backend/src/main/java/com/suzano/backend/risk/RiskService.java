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
     * @return resultado contendo fwi (valor bruto) e level (1-6)
     */
    public RiskResult calculateRisk(double latitude, double longitude) {
        if (apiKey == null || apiKey.isBlank()) {
            log.warn("OpenWeather API key nao configurada, retornando risco default");
            return new RiskResult(0.0, 1);
        }

        try {
            WeatherData weather = fetchWeatherData(latitude, longitude);
            double fwi = FWICalculator.computeFWI(weather, DEFAULT_PREV_FFMC, DEFAULT_PREV_DMC, DEFAULT_PREV_DC);
            int level = calculateLevel(fwi);

            log.info("FWI calculado: {} -> level: {} para coordenadas ({}, {})",
                    fwi, level, latitude, longitude);

            return new RiskResult(fwi, level);
        } catch (Exception e) {
            log.error("Erro ao calcular risco para coordenadas ({}, {}): {}", latitude, longitude, e.getMessage());
            return new RiskResult(0.0, 1);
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
     * Calcula o nivel de severidade (1-6) baseado no FWI.
     * <p>
     * Niveis de risco conforme classificacao do Fire Weather Index (FWI)
     * do Canadian Forest Fire Danger Rating System, validados no artigo:
     * <pre>
     * Danger Class    FWI Range    Level
     * Very Low        0-1          1
     * Low             2-4          2
     * Moderate        5-8          3
     * High            9-16         4
     * Very High       17-29        5
     * Extreme         30+          6
     * </pre>
     *
     * @param fwi valor do Fire Weather Index calculado
     * @return nivel de 1 a 6
     */
    private int calculateLevel(double fwi) {
        if (fwi <= 1) return 1;     // Very Low
        if (fwi <= 4) return 2;     // Low
        if (fwi <= 8) return 3;     // Moderate
        if (fwi <= 16) return 4;    // High
        if (fwi <= 29) return 5;    // Very High
        return 6;                    // Extreme
    }

    /**
     * Resultado do calculo de risco.
     *
     * @param fwi   valor bruto do Fire Weather Index calculado
     * @param level nivel de severidade (1-6) conforme classificacao do artigo
     */
    public record RiskResult(double fwi, int level) {}
}
