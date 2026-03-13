package com.suzano.risk;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.suzano.risk.fwi.DC;

/**
 * Testes unitarios para a classe DC.
 *
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */

public class DCTest {

    @Test
    void shouldIncreaseWhenNoRain() {

        double result = DC.compute(30, 0, 200);

        assertTrue(result > 200);
    }

    @Test
    void shouldDecreaseWithHeavyRain() {

        double result = DC.compute(25, 20, 300);

        assertTrue(result < 300);
    }

    @Test
    void shouldIgnoreSmallRain() {

        double result = DC.compute(25, 1, 200);

        assertTrue(result > 200);
    }

    @Test
    void shouldReturnValidNumber() {

        double result = DC.compute(20, 5, 250);

        assertFalse(Double.isNaN(result));
    }
}