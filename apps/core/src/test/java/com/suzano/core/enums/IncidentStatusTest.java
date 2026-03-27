package com.suzano.core.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para o enum IncidentStatus.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class IncidentStatusTest {

    @Test
    void allValuesExist() {
        assertEquals(4, IncidentStatus.values().length);
        assertNotNull(IncidentStatus.OPEN);
        assertNotNull(IncidentStatus.WAITING_OPERATOR);
        assertNotNull(IncidentStatus.IN_PROGRESS);
        assertNotNull(IncidentStatus.SOLVED);
    }

    @Test
    void displayNamesAreDefined() {
        assertEquals("Aberta", IncidentStatus.OPEN.getDisplayName());
        assertEquals("Aguardando Operador", IncidentStatus.WAITING_OPERATOR.getDisplayName());
        assertEquals("Em Andamento", IncidentStatus.IN_PROGRESS.getDisplayName());
        assertEquals("Resolvida", IncidentStatus.SOLVED.getDisplayName());
    }

    @Test
    void descriptionsAreDefined() {
        assertNotNull(IncidentStatus.OPEN.getDescription());
        assertNotNull(IncidentStatus.WAITING_OPERATOR.getDescription());
        assertNotNull(IncidentStatus.IN_PROGRESS.getDescription());
        assertNotNull(IncidentStatus.SOLVED.getDescription());

        assertFalse(IncidentStatus.OPEN.getDescription().isEmpty());
        assertFalse(IncidentStatus.WAITING_OPERATOR.getDescription().isEmpty());
        assertFalse(IncidentStatus.IN_PROGRESS.getDescription().isEmpty());
        assertFalse(IncidentStatus.SOLVED.getDescription().isEmpty());
    }

    @Test
    void isActiveSuccess() {
        assertTrue(IncidentStatus.OPEN.isActive());
        assertTrue(IncidentStatus.WAITING_OPERATOR.isActive()); // Ativo pois ainda aguarda alocação
        assertTrue(IncidentStatus.IN_PROGRESS.isActive());
        assertFalse(IncidentStatus.SOLVED.isActive());
    }

    @Test
    void canAddReportsSuccess() {
        assertTrue(IncidentStatus.OPEN.canAddReports());
        assertFalse(IncidentStatus.WAITING_OPERATOR.canAddReports());
        assertTrue(IncidentStatus.IN_PROGRESS.canAddReports());
        assertFalse(IncidentStatus.SOLVED.canAddReports());
    }

    @Test
    void nextSuccess() {
        assertEquals(IncidentStatus.WAITING_OPERATOR, IncidentStatus.OPEN.next());
        assertEquals(IncidentStatus.IN_PROGRESS, IncidentStatus.WAITING_OPERATOR.next());
        assertEquals(IncidentStatus.SOLVED, IncidentStatus.IN_PROGRESS.next());
        assertEquals(IncidentStatus.SOLVED, IncidentStatus.SOLVED.next());
    }

    @Test
    void valueOfSuccess() {
        assertEquals(IncidentStatus.OPEN, IncidentStatus.valueOf("OPEN"));
        assertEquals(IncidentStatus.WAITING_OPERATOR, IncidentStatus.valueOf("WAITING_OPERATOR"));
        assertEquals(IncidentStatus.IN_PROGRESS, IncidentStatus.valueOf("IN_PROGRESS"));
        assertEquals(IncidentStatus.SOLVED, IncidentStatus.valueOf("SOLVED"));
    }

    @Test
    void valueOfInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            IncidentStatus.valueOf("INVALID");
        });
    }
}
