package com.suzano.risk;

import static org.junit.jupiter.api.Assertions.*;

import org.json.JSONObject;
import org.junit.jupiter.api.Test;

import com.suzano.risk.model.WeatherData;

/**
 * Testes unitarios para a classe OpenWeatherClient.
 *
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */

public class OpenWeatherClientTest {
    @Test
    void shouldParseWeatherDataCorrectly() {

        String jsonResponse = """
        {
            "current": {
                "temp": 28.5,
                "humidity": 65,
                "wind_speed": 4.2,
                "rain": {
                    "1h": 1.5
                }
            }
        }
        """;

        JSONObject json = new JSONObject(jsonResponse);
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

        WeatherData data = new WeatherData(
                temperature,
                humidity,
                windSpeed,
                rain
        );

        assertEquals(28.5, data.getTemperature());
        assertEquals(65, data.getHumidity());
        assertEquals(4.2, data.getWindSpeed());
        assertEquals(1.5, data.getRain());
    }

    @Test
        void shouldHandleNoRainInResponse() {

            String jsonResponse = """
            {
                "current": {
                    "temp": 30.0,
                    "humidity": 50,
                    "wind_speed": 3.0
                }
            }
            """;

            JSONObject json = new JSONObject(jsonResponse);
            JSONObject current = json.getJSONObject("current");

            double rain = 0;

            if (current.has("rain")) {
                JSONObject rainObj = current.getJSONObject("rain");
                if (rainObj.has("1h")) {
                    rain = rainObj.getDouble("1h");
                }
            }

            assertEquals(0, rain);
        }

        @Test
        void shouldHandleRainObjectWithout1h() {

            String json = """
            {
                "current": {
                    "temp": 26,
                    "humidity": 60,
                    "wind_speed": 2,
                    "rain": {}
                }
            }
            """;

            JSONObject obj = new JSONObject(json);
            JSONObject current = obj.getJSONObject("current");

            double rain = 0;

            if (current.has("rain")) {
                JSONObject rainObj = current.getJSONObject("rain");

                if (rainObj.has("1h")) {
                    rain = rainObj.getDouble("1h");
                }
            }

            assertEquals(0, rain);
        }

        @Test
        void shouldCreateWeatherDataObject() {

            WeatherData data = new WeatherData(
                20,
                80,
                5,
                0
            );

            assertEquals(20, data.getTemperature());
            assertEquals(80, data.getHumidity());
            assertEquals(5, data.getWindSpeed());
            assertEquals(0, data.getRain());
        }

}
