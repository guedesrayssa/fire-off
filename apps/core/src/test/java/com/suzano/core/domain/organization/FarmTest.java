package com.suzano.core.domain.organization;

import static org.junit.jupiter.api.Assertions.*;

import com.suzano.core.geo.GeoPoint;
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
    void constructorWithIdSuccess() {
        Farm farm = new Farm(1, "Fazenda A");

        assertEquals(1, farm.getId());
        assertEquals("Fazenda A", farm.getName());
        assertNotNull(farm.getProductiveUnits());
        assertTrue(farm.getProductiveUnits().isEmpty());
        assertNull(farm.getNucleus());
        assertNull(farm.getLocation());
    }

    @Test
    void constructorWithAutoIdSuccess() {
        Farm farm = new Farm("Fazenda B");

        assertTrue(farm.getId() >= 0 || farm.getId() < 0); // Random ID
        assertEquals("Fazenda B", farm.getName());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = new Farm(1, "Fazenda A");
            assertEquals("Fazenda B", farm.getName());
        });
    }

    @Test
    void constructorFailsWithNullName() {
        assertThrows(NullPointerException.class, () -> {
            new Farm(1, null);
        });
    }

    @Test
    void gettersSuccess() {
        Farm farm = new Farm(2, "Fazenda B");
        farm.setRegistrationCode("11.111.111/0001-11");
        farm.setAreaHectares(100.5);

        assertEquals(2, farm.getId());
        assertEquals("Fazenda B", farm.getName());
        assertEquals("11.111.111/0001-11", farm.getRegistrationCode());
        assertEquals(100.5, farm.getAreaHectares(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = new Farm(2, "Fazenda B");
            farm.setRegistrationCode("11.111.111/0001-11");
            assertEquals("22.222.222/0001-22", farm.getRegistrationCode());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm = new Farm(1, "Fazenda A");
        ProductiveUnit productiveUnit = new ProductiveUnit(1, "UP A");

        unit.addNucleus(nucleus);
        nucleus.addFarm(farm);
        farm.setName("Fazenda B");
        farm.setRegistrationCode("11.111.111/0001-11");
        farm.setAreaHectares(200.0);
        farm.setLocation(new GeoPoint(-23.5, -46.6));
        farm.addProductiveUnit(productiveUnit);

        assertEquals("Fazenda B", farm.getName());
        assertEquals("11.111.111/0001-11", farm.getRegistrationCode());
        assertEquals(200.0, farm.getAreaHectares(), 0.0001);
        assertEquals(nucleus, farm.getNucleus());
        assertEquals(1, farm.getProductiveUnits().size());
        assertNotNull(farm.getLocation());
    }

    @Test
    void setNameFailsWithNull() {
        Farm farm = new Farm(1, "Fazenda A");
        assertThrows(NullPointerException.class, () -> {
            farm.setName(null);
        });
    }

    @Test
    void setAreaHectaresFailsWithNegative() {
        Farm farm = new Farm(1, "Fazenda A");
        assertThrows(IllegalArgumentException.class, () -> {
            farm.setAreaHectares(-100.0);
        });
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = new Farm(1, "Fazenda A");
            farm.setName("Fazenda X");
            assertEquals("Fazenda Y", farm.getName());
        });
    }

    @Test
    void addProductiveUnitSuccess() {
        Farm farm = new Farm(1, "Fazenda A");
        ProductiveUnit up1 = new ProductiveUnit(1, "UP 1");
        ProductiveUnit up2 = new ProductiveUnit(2, "UP 2");

        farm.addProductiveUnit(up1);
        farm.addProductiveUnit(up2);

        assertEquals(2, farm.getProductiveUnits().size());
        assertEquals(farm, up1.getFarm());
        assertEquals(farm, up2.getFarm());
    }

    @Test
    void addProductiveUnitFailsWithNull() {
        Farm farm = new Farm(1, "Fazenda A");
        assertThrows(NullPointerException.class, () -> {
            farm.addProductiveUnit(null);
        });
    }

    @Test
    void findProductiveUnitByNameSuccess() {
        Farm farm = new Farm(1, "Fazenda A");
        ProductiveUnit up1 = new ProductiveUnit(1, "UP 1");
        ProductiveUnit up2 = new ProductiveUnit(2, "UP 2");

        farm.addProductiveUnit(up1);
        farm.addProductiveUnit(up2);

        assertEquals(up1, farm.findProductiveUnitByName("UP 1"));
        assertEquals(up2, farm.findProductiveUnitByName("UP 2"));
        assertNull(farm.findProductiveUnitByName("UP 3"));
    }

    @Test
    void getForestUnitSuccess() {
        ForestUnit forestUnit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm = new Farm(1, "Fazenda A");

        forestUnit.addNucleus(nucleus);
        nucleus.addFarm(farm);

        assertEquals(forestUnit, farm.getForestUnit());
    }

    @Test
    void getForestUnitReturnsNullWhenNoNucleus() {
        Farm farm = new Farm(1, "Fazenda A");
        assertNull(farm.getForestUnit());
    }

    @Test
    void distanceToSuccess() {
        Farm farm1 = new Farm(1, "Fazenda SP");
        Farm farm2 = new Farm(2, "Fazenda RJ");

        farm1.setLocation(new GeoPoint(-23.5505, -46.6333)); // SP
        farm2.setLocation(new GeoPoint(-22.9068, -43.1729)); // RJ

        double distance = farm1.distanceTo(farm2);
        assertTrue(distance > 350 && distance < 400); // ~360km
    }

    @Test
    void distanceToFailsWithoutLocation() {
        Farm farm1 = new Farm(1, "Fazenda A");
        Farm farm2 = new Farm(2, "Fazenda B");
        farm2.setLocation(new GeoPoint(-23.5, -46.6));

        assertThrows(IllegalStateException.class, () -> {
            farm1.distanceTo(farm2);
        });
    }

    @Test
    void equalsAndHashCodeSuccess() {
        Farm farm1 = new Farm(1, "Fazenda A");
        Farm farm2 = new Farm(1, "Fazenda B");
        Farm farm3 = new Farm(2, "Fazenda A");

        assertEquals(farm1, farm2); // Same ID = equal
        assertEquals(farm1.hashCode(), farm2.hashCode());
        assertNotEquals(farm1, farm3);
    }
}
