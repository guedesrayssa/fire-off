package com.suzano.risk;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.suzano.risk.fwi.DMC;

/**
 * Testes unitarios para a classe DMC.
 *
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */

public class DMCTest {

    @Test
    void shouldIncreaseDMCWhenNoRain() {

        double temperature = 30;
        double humidity = 40;
        double rain = 0;
        double prevDMC = 20;

        double result = DMC.compute(temperature, humidity, rain, prevDMC);

        assertTrue(result > prevDMC);
    }

    @Test
    void shouldIgnoreSmallRain() {

        double temperature = 30;
        double humidity = 40;
        double rain = 1.0; // menor que 1.5 mm
        double prevDMC = 20;

        double result = DMC.compute(temperature, humidity, rain, prevDMC);

        assertTrue(result > prevDMC);
    }

    @Test
    void shouldDecreaseDMCWhenRainIsHigh() {

        double temperature = 25;
        double humidity = 60;
        double rain = 10;
        double prevDMC = 40;

        double result = DMC.compute(temperature, humidity, rain, prevDMC);

        assertTrue(result < prevDMC);
    }

    @Test
    void shouldReturnValidNumber() {

        double temperature = 20;
        double humidity = 50;
        double rain = 5;
        double prevDMC = 30;

        double result = DMC.compute(temperature, humidity, rain, prevDMC);

        assertFalse(Double.isNaN(result));
    }
}