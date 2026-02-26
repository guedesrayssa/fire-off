package com.suzano.core.enums;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para o enum ReportSource.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class ReportSourceTest {

    @Test
    void allValuesExist() {
        assertEquals(6, ReportSource.values().length);
        assertNotNull(ReportSource.SATELLITE);
        assertNotNull(ReportSource.TOWER);
        assertNotNull(ReportSource.PATROL);
        assertNotNull(ReportSource.CITIZEN);
        assertNotNull(ReportSource.SENSOR);
        assertNotNull(ReportSource.AIRCRAFT);
    }

    @Test
    void displayNamesAreDefined() {
        assertEquals("Satélite", ReportSource.SATELLITE.getDisplayName());
        assertEquals("Torre de Vigilância", ReportSource.TOWER.getDisplayName());
        assertEquals("Patrulha", ReportSource.PATROL.getDisplayName());
        assertEquals("Cidadão", ReportSource.CITIZEN.getDisplayName());
        assertEquals("Sensor IoT", ReportSource.SENSOR.getDisplayName());
        assertEquals("Vigilância Aérea", ReportSource.AIRCRAFT.getDisplayName());
    }

    @Test
    void descriptionsAreDefined() {
        for (ReportSource source : ReportSource.values()) {
            assertNotNull(source.getDescription());
            assertFalse(source.getDescription().isEmpty());
        }
    }

    @Test
    void isAutomatedSuccess() {
        assertTrue(ReportSource.SATELLITE.isAutomated());
        assertFalse(ReportSource.TOWER.isAutomated());
        assertFalse(ReportSource.PATROL.isAutomated());
        assertFalse(ReportSource.CITIZEN.isAutomated());
        assertTrue(ReportSource.SENSOR.isAutomated());
        assertFalse(ReportSource.AIRCRAFT.isAutomated());
    }

    @Test
    void isHumanSuccess() {
        assertFalse(ReportSource.SATELLITE.isHuman());
        assertTrue(ReportSource.TOWER.isHuman());
        assertTrue(ReportSource.PATROL.isHuman());
        assertTrue(ReportSource.CITIZEN.isHuman());
        assertFalse(ReportSource.SENSOR.isHuman());
        assertTrue(ReportSource.AIRCRAFT.isHuman());
    }

    @Test
    void automatedAndHumanAreMutuallyExclusive() {
        for (ReportSource source : ReportSource.values()) {
            assertNotEquals(source.isAutomated(), source.isHuman(),
                    "Source " + source + " deve ser automatizado XOR humano");
        }
    }

    @Test
    void baseConfidenceIsInRange() {
        for (ReportSource source : ReportSource.values()) {
            assertTrue(source.getBaseConfidence() >= 0.0);
            assertTrue(source.getBaseConfidence() <= 1.0);
        }
    }

    @Test
    void baseConfidenceValues() {
        assertEquals(0.85, ReportSource.SATELLITE.getBaseConfidence(), 0.001);
        assertEquals(0.95, ReportSource.TOWER.getBaseConfidence(), 0.001);
        assertEquals(0.90, ReportSource.PATROL.getBaseConfidence(), 0.001);
        assertEquals(0.70, ReportSource.CITIZEN.getBaseConfidence(), 0.001);
        assertEquals(0.80, ReportSource.SENSOR.getBaseConfidence(), 0.001);
        assertEquals(0.95, ReportSource.AIRCRAFT.getBaseConfidence(), 0.001);
    }

    @Test
    void requiresVerificationSuccess() {
        // Confianca < 0.80 requer verificacao
        assertFalse(ReportSource.SATELLITE.requiresVerification()); // 0.85
        assertFalse(ReportSource.TOWER.requiresVerification()); // 0.95
        assertFalse(ReportSource.PATROL.requiresVerification()); // 0.90
        assertTrue(ReportSource.CITIZEN.requiresVerification()); // 0.70
        assertFalse(ReportSource.SENSOR.requiresVerification()); // 0.80
        assertFalse(ReportSource.AIRCRAFT.requiresVerification()); // 0.95
    }

    @Test
    void valueOfSuccess() {
        assertEquals(ReportSource.SATELLITE, ReportSource.valueOf("SATELLITE"));
        assertEquals(ReportSource.TOWER, ReportSource.valueOf("TOWER"));
        assertEquals(ReportSource.PATROL, ReportSource.valueOf("PATROL"));
        assertEquals(ReportSource.CITIZEN, ReportSource.valueOf("CITIZEN"));
        assertEquals(ReportSource.SENSOR, ReportSource.valueOf("SENSOR"));
        assertEquals(ReportSource.AIRCRAFT, ReportSource.valueOf("AIRCRAFT"));
    }

    @Test
    void valueOfInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            ReportSource.valueOf("INVALID");
        });
    }
}
