package com.suzano.risk;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.suzano.risk.fwi.BUI;

public class BUITest {

    @Test
    void shouldIncreaseWithMoreFuel() {

        double buiLow = BUI.compute(10, 20);
        double buiHigh = BUI.compute(40, 80);

        assertTrue(buiHigh > buiLow);
    }

    @Test
    void shouldBeZeroOrPositive() {

        double bui = BUI.compute(0, 0);

        assertTrue(bui >= 0);
    }

    @Test
    void shouldHandleLargeValues() {

        double bui = BUI.compute(200, 500);

        assertFalse(Double.isNaN(bui));
    }
}