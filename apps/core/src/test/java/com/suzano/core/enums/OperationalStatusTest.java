package com.suzano.core.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para o enum OperationalStatus.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class OperationalStatusTest {

    @Test
    void allValuesExist() {
        assertEquals(6, OperationalStatus.values().length);
        assertNotNull(OperationalStatus.AVAILABLE);
        assertNotNull(OperationalStatus.DISPATCHED);
        assertNotNull(OperationalStatus.ON_SITE);
        assertNotNull(OperationalStatus.RETURNING);
        assertNotNull(OperationalStatus.MAINTENANCE);
        assertNotNull(OperationalStatus.OUT_OF_SERVICE);
    }

    @Test
    void displayNamesAreDefined() {
        assertEquals("Disponível", OperationalStatus.AVAILABLE.getDisplayName());
        assertEquals("Despachado", OperationalStatus.DISPATCHED.getDisplayName());
        assertEquals("No Local", OperationalStatus.ON_SITE.getDisplayName());
        assertEquals("Retornando", OperationalStatus.RETURNING.getDisplayName());
        assertEquals("Em Manutenção", OperationalStatus.MAINTENANCE.getDisplayName());
        assertEquals("Fora de Serviço", OperationalStatus.OUT_OF_SERVICE.getDisplayName());
    }

    @Test
    void descriptionsAreDefined() {
        for (OperationalStatus status : OperationalStatus.values()) {
            assertNotNull(status.getDescription());
            assertFalse(status.getDescription().isEmpty());
        }
    }

    @Test
    void isAvailableForDispatchSuccess() {
        assertTrue(OperationalStatus.AVAILABLE.isAvailableForDispatch());
        assertFalse(OperationalStatus.DISPATCHED.isAvailableForDispatch());
        assertFalse(OperationalStatus.ON_SITE.isAvailableForDispatch());
        assertFalse(OperationalStatus.RETURNING.isAvailableForDispatch());
        assertFalse(OperationalStatus.MAINTENANCE.isAvailableForDispatch());
        assertFalse(OperationalStatus.OUT_OF_SERVICE.isAvailableForDispatch());
    }

    @Test
    void isOperatingSuccess() {
        assertFalse(OperationalStatus.AVAILABLE.isOperating());
        assertTrue(OperationalStatus.DISPATCHED.isOperating());
        assertTrue(OperationalStatus.ON_SITE.isOperating());
        assertTrue(OperationalStatus.RETURNING.isOperating());
        assertFalse(OperationalStatus.MAINTENANCE.isOperating());
        assertFalse(OperationalStatus.OUT_OF_SERVICE.isOperating());
    }

    @Test
    void isUnavailableSuccess() {
        assertFalse(OperationalStatus.AVAILABLE.isUnavailable());
        assertFalse(OperationalStatus.DISPATCHED.isUnavailable());
        assertFalse(OperationalStatus.ON_SITE.isUnavailable());
        assertFalse(OperationalStatus.RETURNING.isUnavailable());
        assertTrue(OperationalStatus.MAINTENANCE.isUnavailable());
        assertTrue(OperationalStatus.OUT_OF_SERVICE.isUnavailable());
    }

    @Test
    void statusCategoriesAreMutuallyExclusive() {
        for (OperationalStatus status : OperationalStatus.values()) {
            int categoryCount = 0;
            if (status.isAvailableForDispatch()) categoryCount++;
            if (status.isOperating()) categoryCount++;
            if (status.isUnavailable()) categoryCount++;

            // Cada status deve pertencer a exatamente uma categoria
            assertEquals(1, categoryCount,
                    "Status " + status + " deve pertencer a exatamente uma categoria");
        }
    }

    @Test
    void valueOfSuccess() {
        assertEquals(OperationalStatus.AVAILABLE, OperationalStatus.valueOf("AVAILABLE"));
        assertEquals(OperationalStatus.DISPATCHED, OperationalStatus.valueOf("DISPATCHED"));
        assertEquals(OperationalStatus.ON_SITE, OperationalStatus.valueOf("ON_SITE"));
        assertEquals(OperationalStatus.RETURNING, OperationalStatus.valueOf("RETURNING"));
        assertEquals(OperationalStatus.MAINTENANCE, OperationalStatus.valueOf("MAINTENANCE"));
        assertEquals(OperationalStatus.OUT_OF_SERVICE, OperationalStatus.valueOf("OUT_OF_SERVICE"));
    }

    @Test
    void valueOfInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            OperationalStatus.valueOf("INVALID");
        });
    }
}
