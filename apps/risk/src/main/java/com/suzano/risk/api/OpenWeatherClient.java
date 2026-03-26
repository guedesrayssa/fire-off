package com.suzano.risk.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONObject;

import com.suzano.risk.model.WeatherData;

/**
 * Cliente HTTP para a API OpenWeather.
 * <p>
 * Responsavel por obter dados meteorologicos em tempo real da API OpenWeather
 * One Call 3.0, utilizados no calculo do Fire Weather Index (FWI).
 * </p>
 * <p>
 * A chave da API e carregada automaticamente via {@link ConfigLoader}.
 * </p>
 *
 * @see WeatherData
 * @see ConfigLoader
 *
 * @author Grupo 04
 * @version 0.4
 * @since Sprint 4
 */
public class OpenWeatherClient {
    private static final String API_KEY = ConfigLoader.getOpenWeatherApiKey();

    /**
     * Obtem dados meteorologicos atuais para uma coordenada geografica.
     * <p>
     * Realiza uma chamada HTTP GET para a API OpenWeather One Call 3.0
     * e extrai temperatura, umidade, velocidade do vento e precipitacao.
     * </p>
     *
     * @param lat latitude da localizacao em graus decimais
     * @param lon longitude da localizacao em graus decimais
     * @return dados meteorologicos encapsulados em WeatherData
     * @throws IOException          se ocorrer erro de comunicacao com a API
     * @throws InterruptedException se a requisicao for interrompida
     */
    public WeatherData getWeatherData(double lat, double lon)
            throws IOException, InterruptedException {
        String url = "https://api.openweathermap.org/data/3.0/onecall" + "?lat=" + lat + "&lon=" + lon + "&units=metric" + "&appid=" + API_KEY;

        HttpClient client = HttpClient.newHttpClient();

        HttpRequest request = HttpRequest.newBuilder().uri(URI.create(url)).GET().build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());

        JSONObject json = new JSONObject(response.body());
        JSONObject current = json.getJSONObject("current");

        double temperature = current.getDouble("temp");
        double humidity = current.getDouble("humidity");
        double windSpeed = current.getDouble("wind_speed");

        double rain = 0;

        if (current.has("rain")) {
            JSONObject rainObj = current.getJSONObject("rain");

            if (rainObj.has("1h")) {
                rain = rainObj.getDouble("1h");
            }
        }

        return new WeatherData(
                temperature,
                humidity,
                windSpeed,
                rain
        );
    }
}
