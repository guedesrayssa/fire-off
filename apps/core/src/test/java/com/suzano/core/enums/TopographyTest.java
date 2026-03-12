package com.suzano.core.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para o enum Topography.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class TopographyTest {

    @Test
    void allValuesExist() {
        assertEquals(5, Topography.values().length);
        assertNotNull(Topography.FLAT);
        assertNotNull(Topography.GENTLE);
        assertNotNull(Topography.ROLLING);
        assertNotNull(Topography.HILLY);
        assertNotNull(Topography.STEEP);
    }

    @Test
    void displayNamesAreDefined() {
        assertEquals("Plano", Topography.FLAT.getDisplayName());
        assertEquals("Suave ondulado", Topography.GENTLE.getDisplayName());
        assertEquals("Ondulado", Topography.ROLLING.getDisplayName());
        assertEquals("Montanhoso", Topography.HILLY.getDisplayName());
        assertEquals("Escarpado", Topography.STEEP.getDisplayName());
    }

    @Test
    void riskModifiersAreInRange() {
        for (Topography topo : Topography.values()) {
            assertTrue(topo.getRiskModifier() >= 0.0);
            assertTrue(topo.getRiskModifier() <= 1.0);
        }
    }

    @Test
    void riskModifiersIncreaseWithSteepness() {
        assertTrue(Topography.FLAT.getRiskModifier() < Topography.GENTLE.getRiskModifier());
        assertTrue(Topography.GENTLE.getRiskModifier() < Topography.ROLLING.getRiskModifier());
        assertTrue(Topography.ROLLING.getRiskModifier() < Topography.HILLY.getRiskModifier());
        assertTrue(Topography.HILLY.getRiskModifier() < Topography.STEEP.getRiskModifier());
    }

    @Test
    void maxSlopePercentsAreDefined() {
        assertEquals(3, Topography.FLAT.getMaxSlopePercent());
        assertEquals(8, Topography.GENTLE.getMaxSlopePercent());
        assertEquals(20, Topography.ROLLING.getMaxSlopePercent());
        assertEquals(45, Topography.HILLY.getMaxSlopePercent());
        assertEquals(100, Topography.STEEP.getMaxSlopePercent());
    }

    @Test
    void isDifficultAccessSuccess() {
        assertFalse(Topography.FLAT.isDifficultAccess());
        assertFalse(Topography.GENTLE.isDifficultAccess());
        assertTrue(Topography.ROLLING.isDifficultAccess());
        assertTrue(Topography.HILLY.isDifficultAccess());
        assertTrue(Topography.STEEP.isDifficultAccess());
    }

    @Test
    void requiresAerialSupportSuccess() {
        assertFalse(Topography.FLAT.requiresAerialSupport());
        assertFalse(Topography.GENTLE.requiresAerialSupport());
        assertFalse(Topography.ROLLING.requiresAerialSupport());
        assertTrue(Topography.HILLY.requiresAerialSupport());
        assertTrue(Topography.STEEP.requiresAerialSupport());
    }

    @Test
    void fromSlopeSuccess() {
        assertEquals(Topography.FLAT, Topography.fromSlope(0));
        assertEquals(Topography.FLAT, Topography.fromSlope(3));
        assertEquals(Topography.GENTLE, Topography.fromSlope(4));
        assertEquals(Topography.GENTLE, Topography.fromSlope(8));
        assertEquals(Topography.ROLLING, Topography.fromSlope(9));
        assertEquals(Topography.ROLLING, Topography.fromSlope(20));
        assertEquals(Topography.HILLY, Topography.fromSlope(21));
        assertEquals(Topography.HILLY, Topography.fromSlope(45));
        assertEquals(Topography.STEEP, Topography.fromSlope(46));
        assertEquals(Topography.STEEP, Topography.fromSlope(100));
    }

    @Test
    void valueOfSuccess() {
        assertEquals(Topography.FLAT, Topography.valueOf("FLAT"));
        assertEquals(Topography.GENTLE, Topography.valueOf("GENTLE"));
        assertEquals(Topography.ROLLING, Topography.valueOf("ROLLING"));
        assertEquals(Topography.HILLY, Topography.valueOf("HILLY"));
        assertEquals(Topography.STEEP, Topography.valueOf("STEEP"));
    }

    @Test
    void valueOfInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            Topography.valueOf("INVALID");
        });
    }
}
