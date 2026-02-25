package com.suzano.core.domain.organization;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe Nucleus.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class NucleusTest {

    @Test
    void constructorSuccess() {
        Nucleus nucleus = new Nucleus("1", "Nucleo A");
        assertEquals("1", nucleus.getId());
        assertEquals("Nucleo A", nucleus.getName());
        assertNotNull(nucleus.getFarms());
        assertTrue(nucleus.getFarms().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Nucleus nucleus = new Nucleus("1", "Nucleo A");
            assertEquals("Nucleo B", nucleus.getName());
        });
    }

    @Test
    void gettersSuccess() {
        Nucleus nucleus = new Nucleus("2", "Nucleo B");
        assertEquals("2", nucleus.getId());
        assertEquals("Nucleo B", nucleus.getName());
        assertTrue(nucleus.getFarms().isEmpty());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Nucleus nucleus = new Nucleus("2", "Nucleo B");
            assertEquals("3", nucleus.getId());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit unit = new ForestUnit("1", "UF Norte", "SP");
        Nucleus nucleus = new Nucleus("1", "Nucleo A");
        Farm farm = new Farm("1", "Fazenda A");

        unit.addNucleus(nucleus);
        nucleus.setName("Nucleo B");
        nucleus.addFarm(farm);

        assertEquals("Nucleo B", nucleus.getName());
        assertEquals(unit, nucleus.getForestUnit());
        assertEquals(1, nucleus.getFarms().size());
        assertEquals(farm, nucleus.getFarms().get(0));
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Nucleus nucleus = new Nucleus("1", "Nucleo A");
            nucleus.setName("Nucleo C");
            assertEquals("Nucleo D", nucleus.getName());
        });
    }
}
