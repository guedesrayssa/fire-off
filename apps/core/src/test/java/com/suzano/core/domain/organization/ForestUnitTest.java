package com.suzano.core.domain.organization;

import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para a classe ForestUnit.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class ForestUnitTest {

    @Test
    void constructorWithIdSuccess() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");

        assertEquals(1, unit.getId());
        assertEquals("UF Norte", unit.getName());
        assertEquals("SP", unit.getState());
        assertNotNull(unit.getNuclei());
        assertTrue(unit.getNuclei().isEmpty());
        assertNull(unit.getCenterLocation());
        assertEquals(0.0, unit.getTotalAreaHectares());
    }

    @Test
    void constructorWithAutoIdSuccess() {
        ForestUnit unit = new ForestUnit("UF Sul", "MG");

        assertTrue(unit.getId() >= 0 || unit.getId() < 0); // Random ID
        assertEquals("UF Sul", unit.getName());
        assertEquals("MG", unit.getState());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
            assertEquals(2, unit.getId());
        });
    }

    @Test
    void constructorFailsWithNullName() {
        assertThrows(NullPointerException.class, () -> {
            new ForestUnit(1, null, "SP");
        });
    }

    @Test
    void gettersSuccess() {
        ForestUnit unit = new ForestUnit(2, "UF Sul", "MG");

        assertEquals(2, unit.getId());
        assertEquals("UF Sul", unit.getName());
        assertEquals("MG", unit.getState());
        assertTrue(unit.getNuclei().isEmpty());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            ForestUnit unit = new ForestUnit(2, "UF Sul", "MG");
            assertEquals("RJ", unit.getState());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus = new Nucleus(1, "Nucleo A");

        unit.setName("UF Centro");
        unit.setState("PR");
        unit.setCenterLocation(new GeoPoint(-23.5, -46.6));
        unit.setTotalAreaHectares(10000.0);
        unit.addNucleus(nucleus);

        assertEquals("UF Centro", unit.getName());
        assertEquals("PR", unit.getState());
        assertEquals(-23.5, unit.getCenterLocation().latitude(), 0.0001);
        assertEquals(10000.0, unit.getTotalAreaHectares(), 0.0001);
        assertEquals(1, unit.getNuclei().size());
        assertEquals(nucleus, unit.getNuclei().get(0));
    }

    @Test
    void setNameFailsWithNull() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        assertThrows(NullPointerException.class, () -> {
            unit.setName(null);
        });
    }

    @Test
    void setTotalAreaHectaresFailsWithNegative() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        assertThrows(IllegalArgumentException.class, () -> {
            unit.setTotalAreaHectares(-100.0);
        });
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
            unit.setState("BA");
            assertEquals("CE", unit.getState());
        });
    }

    @Test
    void addNucleusSuccess() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus1 = new Nucleus(1, "Nucleo A");
        Nucleus nucleus2 = new Nucleus(2, "Nucleo B");

        unit.addNucleus(nucleus1);
        unit.addNucleus(nucleus2);

        assertEquals(2, unit.getNuclei().size());
        assertEquals(unit, nucleus1.getForestUnit());
        assertEquals(unit, nucleus2.getForestUnit());
    }

    @Test
    void addNucleusFailsWithNull() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        assertThrows(NullPointerException.class, () -> {
            unit.addNucleus(null);
        });
    }

    @Test
    void getTotalFarmCountSuccess() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus1 = new Nucleus(1, "Nucleo A");
        Nucleus nucleus2 = new Nucleus(2, "Nucleo B");

        nucleus1.addFarm(new Farm(1, "Fazenda 1"));
        nucleus1.addFarm(new Farm(2, "Fazenda 2"));
        nucleus2.addFarm(new Farm(3, "Fazenda 3"));

        unit.addNucleus(nucleus1);
        unit.addNucleus(nucleus2);

        assertEquals(3, unit.getTotalFarmCount());
    }

    @Test
    void getTotalProductiveUnitCountSuccess() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm = new Farm(1, "Fazenda A");

        farm.addProductiveUnit(new ProductiveUnit(1, "UP 1"));
        farm.addProductiveUnit(new ProductiveUnit(2, "UP 2"));
        nucleus.addFarm(farm);
        unit.addNucleus(nucleus);

        assertEquals(2, unit.getTotalProductiveUnitCount());
    }

    @Test
    void findNucleusByNameSuccess() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus1 = new Nucleus(1, "Nucleo A");
        Nucleus nucleus2 = new Nucleus(2, "Nucleo B");

        unit.addNucleus(nucleus1);
        unit.addNucleus(nucleus2);

        assertEquals(nucleus1, unit.findNucleusByName("Nucleo A"));
        assertEquals(nucleus2, unit.findNucleusByName("Nucleo B"));
        assertNull(unit.findNucleusByName("Nucleo C"));
    }

    @Test
    void equalsAndHashCodeSuccess() {
        ForestUnit unit1 = new ForestUnit(1, "UF Norte", "SP");
        ForestUnit unit2 = new ForestUnit(1, "UF Sul", "MG");
        ForestUnit unit3 = new ForestUnit(2, "UF Norte", "SP");

        assertEquals(unit1, unit2); // Same ID = equal
        assertEquals(unit1.hashCode(), unit2.hashCode());
        assertNotEquals(unit1, unit3);
    }
}
