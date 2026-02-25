package com.suzano.core.domain.organization;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe ForestUnit.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class ForestUnitTest {

    @Test
    void constructorSuccess() {
        ForestUnit unit = new ForestUnit("1", "UF Norte", "SP");
        assertEquals("1", unit.getId());
        assertEquals("UF Norte", unit.getName());
        assertEquals("SP", unit.getState());
        assertNotNull(unit.getNuclei());
        assertTrue(unit.getNuclei().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            ForestUnit unit = new ForestUnit("1", "UF Norte", "SP");
            assertEquals("2", unit.getId());
        });
    }

    @Test
    void gettersSuccess() {
        ForestUnit unit = new ForestUnit("2", "UF Sul", "MG");
        assertEquals("2", unit.getId());
        assertEquals("UF Sul", unit.getName());
        assertEquals("MG", unit.getState());
        assertTrue(unit.getNuclei().isEmpty());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            ForestUnit unit = new ForestUnit("2", "UF Sul", "MG");
            assertEquals("RJ", unit.getState());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit unit = new ForestUnit("1", "UF Norte", "SP");
        Nucleus nucleus = new Nucleus("1", "Nucleo A");

        unit.setName("UF Centro");
        unit.setState("PR");
        unit.addNucleus(nucleus);

        assertEquals("UF Centro", unit.getName());
        assertEquals("PR", unit.getState());
        assertEquals(1, unit.getNuclei().size());
        assertEquals(nucleus, unit.getNuclei().get(0));
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            ForestUnit unit = new ForestUnit("1", "UF Norte", "SP");
            unit.setState("BA");
            assertEquals("CE", unit.getState());
        });
    }
}
