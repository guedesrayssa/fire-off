package com.suzano.risk;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.suzano.risk.fwi.ISI;

/**
 * Testes unitarios para a classe ISI.
 *
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */

public class ISITest {

    @Test
    void shouldIncreaseWithWind() {

        double isiLowWind = ISI.compute(5, 85);
        double isiHighWind = ISI.compute(20, 85);

        assertTrue(isiHighWind > isiLowWind);
    }

    @Test
    void shouldIncreaseWithDryFuel() {

        double isiWet = ISI.compute(10, 70);
        double isiDry = ISI.compute(10, 90);

        assertTrue(isiDry > isiWet);
    }

    @Test
    void shouldBePositive() {

        double isi = ISI.compute(10, 85);

        assertTrue(isi >= 0);
    }
}