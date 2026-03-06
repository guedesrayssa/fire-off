package com.suzano.risk;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.Test;
import com.suzano.risk.fwi.FFMC;


/**
 * Testes unitarios para a classe FFMC.
 *
 * @author Grupo 04
 * @version 0.3
 * @since Sprint 3
 */
class FFMCTest {

    @Test
    void computeSuccess() {

        FFMC ffmc = new FFMC();

        double result = ffmc.compute(
                85.0,   // ffmcPrev
                25.0,   // temperature
                40.0,   // humidity
                10.0,   // windSpeed
                0.0     // rain
        );

        assertTrue(result > 0);
        assertTrue(result <= 101);
    }

    @Test
    void computeFailure() {

        assertThrows(AssertionError.class, () -> {

            FFMC ffmc = new FFMC();

            double result = ffmc.compute(
                    85.0,
                    25.0,
                    40.0,
                    10.0,
                    0.0
            );

            assertEquals(10.0, result); // valor obviamente incorreto
        });
    }

    @Test
    void rainDecreasesFFMC() {

        FFMC ffmc = new FFMC();

        double noRain = ffmc.compute(
                85.0,
                25.0,
                40.0,
                10.0,
                0.0
        );

        double withRain = ffmc.compute(
                85.0,
                25.0,
                40.0,
                10.0,
                10.0
        );

        assertTrue(withRain < noRain);
    }

    @Test
    void highHumidityReducesFFMC() {

        FFMC ffmc = new FFMC();

        double lowHumidity = ffmc.compute(
                85.0,
                25.0,
                20.0,
                10.0,
                0.0
        );

        double highHumidity = ffmc.compute(
                85.0,
                25.0,
                90.0,
                10.0,
                0.0
        );

        assertTrue(highHumidity < lowHumidity);
    }

    @Test
    void windIncreasesDrying() {

        FFMC ffmc = new FFMC();

        double lowWind = ffmc.compute(
                85.0,
                25.0,
                40.0,
                2.0,
                0.0
        );

        double highWind = ffmc.compute(
                85.0,
                25.0,
                40.0,
                20.0,
                0.0
        );

        assertTrue(highWind > lowWind);
    }

    @Test
    void resultIsAlwaysWithinValidRange() {

        FFMC ffmc = new FFMC();

        double result = ffmc.compute(
                50.0,
                30.0,
                30.0,
                15.0,
                0.0
        );

        assertTrue(result >= 0);
        assertTrue(result <= 101);
    }

}
