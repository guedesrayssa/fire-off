package com.suzano.risk;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.suzano.risk.model.WeatherData;

import com.suzano.risk.fwi.FWICalculator;

/**
 * Testes unitarios para a classe FWICalculator.
 *
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */

public class FWICalculatorTest {

    @Test
    void shouldComputeFWIWithoutErrors() {

        WeatherData weather = new WeatherData(
                30,   // temperatura
                40,   // umidade
                10,   // vento
                0     // chuva
        );

        double fwi = FWICalculator.computeFWI(
                weather,
                85,   // prevFFMC
                6,    // prevDMC
                15    // prevDC
        );

        assertFalse(Double.isNaN(fwi));
    }

    @Test
    void shouldReturnNonNegativeFWI() {

        WeatherData weather = new WeatherData(
                25,
                50,
                5,
                0
        );

        double fwi = FWICalculator.computeFWI(
                weather,
                80,
                10,
                20
        );

        assertTrue(fwi >= 0);
    }

    @Test
    void shouldIncreaseWithHigherFireRiskConditions() {

        WeatherData mildWeather = new WeatherData(
                20,
                70,
                5,
                0
        );

        WeatherData extremeWeather = new WeatherData(
                35,
                20,
                25,
                0
        );

        double fwiMild = FWICalculator.computeFWI(
                mildWeather,
                80,
                10,
                20
        );

        double fwiExtreme = FWICalculator.computeFWI(
                extremeWeather,
                80,
                10,
                20
        );

        assertTrue(fwiExtreme > fwiMild);
    }

    @Test
    void shouldDecreaseWithRain() {

        WeatherData dryWeather = new WeatherData(
                30,
                40,
                10,
                0
        );

        WeatherData rainyWeather = new WeatherData(
                30,
                40,
                10,
                10
        );

        double fwiDry = FWICalculator.computeFWI(
                dryWeather,
                85,
                10,
                20
        );

        double fwiRain = FWICalculator.computeFWI(
                rainyWeather,
                85,
                10,
                20
        );

        assertTrue(fwiDry > fwiRain);
    }
}