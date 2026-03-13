package com.suzano.risk.api;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

import org.json.JSONObject;

import com.suzano.risk.model.WeatherData;

public class OpenWeatherClient {
    private static final String API_KEY = ConfigLoader.getOpenWeatherApiKey();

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
