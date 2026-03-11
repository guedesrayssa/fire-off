package com.suzano.risk;

import com.suzano.risk.api.OpenWeatherClient;
import com.suzano.risk.model.WeatherData;

public class Main {

    public static void main(String[] args) {

        try {

            OpenWeatherClient client = new OpenWeatherClient();

            // exemplo: coordenadas de São Paulo
            double lat = -23.55;
            double lon = -46.63;

            WeatherData data = client.getWeatherData(lat, lon);

            System.out.println("Temperatura: " + data.getTemperature());
            System.out.println("Umidade: " + data.getHumidity());
            System.out.println("Vento: " + data.getWindSpeed());
            System.out.println("Chuva: " + data.getRain());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}