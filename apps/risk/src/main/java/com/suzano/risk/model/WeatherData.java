package com.suzano.risk.model;

public class WeatherData {
    
    private double temperature;
    private double humidity;
    private double windSpeed;
    private double rain;

    public WeatherData(double temperature, double humidity, double windSpeed, double rain) {

        this.temperature = temperature;
        this.humidity = humidity;
        this.windSpeed = windSpeed;
        this.rain = rain;

    }

    public double getTemperature() {
        return temperature;
    }

    public double getHumidity() {
        return humidity;
    }

    public double getWindSpeed() {
        return windSpeed;
    }

    public double getRain() {
        return rain;
    }

}
