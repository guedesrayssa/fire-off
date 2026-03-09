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
}
