package com.suzano.core.enums;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para o enum FireStatus.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class FireStatusTest {

    @Test
    void allValuesExist() {
        assertEquals(5, FireStatus.values().length);
        assertNotNull(FireStatus.DETECTED);
        assertNotNull(FireStatus.CONFIRMED);
        assertNotNull(FireStatus.IN_RESPONSE);
        assertNotNull(FireStatus.CONTROLLED);
        assertNotNull(FireStatus.EXTINGUISHED);
    }

    @Test
    void displayNamesAreDefined() {
        assertEquals("Detectado", FireStatus.DETECTED.getDisplayName());
        assertEquals("Confirmado", FireStatus.CONFIRMED.getDisplayName());
        assertEquals("Em Atendimento", FireStatus.IN_RESPONSE.getDisplayName());
        assertEquals("Controlado", FireStatus.CONTROLLED.getDisplayName());
        assertEquals("Extinto", FireStatus.EXTINGUISHED.getDisplayName());
    }

    @Test
    void descriptionsAreDefined() {
        for (FireStatus status : FireStatus.values()) {
            assertNotNull(status.getDescription());
            assertFalse(status.getDescription().isEmpty());
        }
    }

    @Test
    void isActiveSuccess() {
        assertTrue(FireStatus.DETECTED.isActive());
        assertTrue(FireStatus.CONFIRMED.isActive());
        assertTrue(FireStatus.IN_RESPONSE.isActive());
        assertTrue(FireStatus.CONTROLLED.isActive());
        assertFalse(FireStatus.EXTINGUISHED.isActive());
    }

    @Test
    void requiresResourcesSuccess() {
        assertTrue(FireStatus.DETECTED.requiresResources());
        assertTrue(FireStatus.CONFIRMED.requiresResources());
        assertTrue(FireStatus.IN_RESPONSE.requiresResources());
        assertFalse(FireStatus.CONTROLLED.requiresResources());
        assertFalse(FireStatus.EXTINGUISHED.requiresResources());
    }

    @Test
    void nextStatusProgression() {
        assertEquals(FireStatus.CONFIRMED, FireStatus.DETECTED.next());
        assertEquals(FireStatus.IN_RESPONSE, FireStatus.CONFIRMED.next());
        assertEquals(FireStatus.CONTROLLED, FireStatus.IN_RESPONSE.next());
        assertEquals(FireStatus.EXTINGUISHED, FireStatus.CONTROLLED.next());
        assertNull(FireStatus.EXTINGUISHED.next());
    }

    @Test
    void fullProgressionCycle() {
        FireStatus status = FireStatus.DETECTED;
        int transitions = 0;

        while (status.next() != null && transitions < 10) {
            status = status.next();
            transitions++;
        }

        assertEquals(4, transitions);
        assertEquals(FireStatus.EXTINGUISHED, status);
    }

    @Test
    void activeStatusesRequireResourcesOrAreControlled() {
        for (FireStatus status : FireStatus.values()) {
            if (status.isActive()) {
                assertTrue(
                    status.requiresResources() || status == FireStatus.CONTROLLED,
                    "Status ativo deve requerer recursos ou estar controlado"
                );
            }
        }
    }

    @Test
    void extinguishedIsTerminal() {
        assertFalse(FireStatus.EXTINGUISHED.isActive());
        assertFalse(FireStatus.EXTINGUISHED.requiresResources());
        assertNull(FireStatus.EXTINGUISHED.next());
    }

    @Test
    void valueOfSuccess() {
        assertEquals(FireStatus.DETECTED, FireStatus.valueOf("DETECTED"));
        assertEquals(FireStatus.CONFIRMED, FireStatus.valueOf("CONFIRMED"));
        assertEquals(FireStatus.IN_RESPONSE, FireStatus.valueOf("IN_RESPONSE"));
        assertEquals(FireStatus.CONTROLLED, FireStatus.valueOf("CONTROLLED"));
        assertEquals(FireStatus.EXTINGUISHED, FireStatus.valueOf("EXTINGUISHED"));
    }

    @Test
    void valueOfInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            FireStatus.valueOf("INVALID");
        });
    }

    @Test
    void ordinalOrder() {
        assertTrue(FireStatus.DETECTED.ordinal() < FireStatus.CONFIRMED.ordinal());
        assertTrue(FireStatus.CONFIRMED.ordinal() < FireStatus.IN_RESPONSE.ordinal());
        assertTrue(FireStatus.IN_RESPONSE.ordinal() < FireStatus.CONTROLLED.ordinal());
        assertTrue(FireStatus.CONTROLLED.ordinal() < FireStatus.EXTINGUISHED.ordinal());
    }
}
