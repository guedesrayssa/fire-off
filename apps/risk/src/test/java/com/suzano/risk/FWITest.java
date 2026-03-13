package com.suzano.risk;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.suzano.risk.fwi.FWI;

/**
 * Testes unitarios para a classe FWI.
 *
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */

public class FWITest {

    @Test
    void shouldIncreaseWithHigherISI() {

        double fwi1 = FWI.compute(2, 30);
        double fwi2 = FWI.compute(10, 30);

        assertTrue(fwi2 > fwi1);
    }

    @Test
    void shouldIncreaseWithHigherBUI() {

        double fwi1 = FWI.compute(5, 10);
        double fwi2 = FWI.compute(5, 80);

        assertTrue(fwi2 > fwi1);
    }

    @Test
    void shouldBePositive() {

        double fwi = FWI.compute(5, 40);

        assertTrue(fwi >= 0);
    }
}