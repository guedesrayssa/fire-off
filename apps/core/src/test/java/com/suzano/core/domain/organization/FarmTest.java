package com.suzano.core.domain.organization;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe Farm.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class FarmTest {

    @Test
    void constructorSuccess() {
        Farm farm = new Farm("1", "Fazenda A");

        assertEquals("1", farm.getId());
        assertEquals("Fazenda A", farm.getName());
        assertNotNull(farm.getProductiveUnits());
        assertTrue(farm.getProductiveUnits().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = new Farm("1", "Fazenda A");
            assertEquals("Fazenda B", farm.getName());
        });
    }

    @Test
    void gettersSuccess() {
        Farm farm = new Farm("2", "Fazenda B");
        farm.setRegistrationCode("11.111.111/0001-11");
        farm.setAreaHectares(100.5);

        assertEquals("2", farm.getId());
        assertEquals("Fazenda B", farm.getName());
        assertEquals("11.111.111/0001-11", farm.getRegistrationCode());
        assertEquals(100.5, farm.getAreaHectares(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = new Farm("2", "Fazenda B");
            farm.setRegistrationCode("11.111.111/0001-11");
            assertEquals("22.222.222/0001-22", farm.getRegistrationCode());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit unit = new ForestUnit("1", "UF Norte", "SP");
        Nucleus nucleus = new Nucleus("1", "Nucleo A");
        Farm farm = new Farm("1", "Fazenda A");
        ProductiveUnit productiveUnit = new ProductiveUnit("1", "UP A");

        unit.addNucleus(nucleus);
        nucleus.addFarm(farm);
        farm.setName("Fazenda B");
        farm.setRegistrationCode("11.111.111/0001-11");
        farm.setAreaHectares(200.0);
        farm.addProductiveUnit(productiveUnit);

        assertEquals("Fazenda B", farm.getName());
        assertEquals("11.111.111/0001-11", farm.getRegistrationCode());
        assertEquals(200.0, farm.getAreaHectares(), 0.0001);
        assertEquals(nucleus, farm.getNucleus());
        assertEquals(1, farm.getProductiveUnits().size());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = new Farm("1", "Fazenda A");
            farm.setName("Fazenda X");
            assertEquals("Fazenda Y", farm.getName());
        });
    }
}
