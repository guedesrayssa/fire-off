package com.suzano.core.domain.organization;

import static org.junit.jupiter.api.Assertions.*;

import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe ProductiveUnit.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class ProductiveUnitTest {

    @Test
    void constructorSuccess() {
        ProductiveUnit unit = new ProductiveUnit("1", "UP A");

        assertEquals("1", unit.getId());
        assertEquals("UP A", unit.getName());
        assertNull(unit.getFarm());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            ProductiveUnit unit = new ProductiveUnit("1", "UP A");
            assertEquals("UP B", unit.getName());
        });
    }

    @Test
    void gettersSuccess() {
        ProductiveUnit unit = new ProductiveUnit("2", "UP B");
        unit.setAreaHectares(50.5);

        assertEquals("2", unit.getId());
        assertEquals("UP B", unit.getName());
        assertEquals(50.5, unit.getAreaHectares(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            ProductiveUnit unit = new ProductiveUnit("2", "UP B");
            assertEquals("3", unit.getId());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit forestUnit = new ForestUnit("1", "UF Norte", "SP");
        Nucleus nucleus = new Nucleus("1", "Nucleo A");
        Farm farm = new Farm("1", "Fazenda A");
        ProductiveUnit unit = new ProductiveUnit("1", "UP A");

        forestUnit.addNucleus(nucleus);
        nucleus.addFarm(farm);
        farm.addProductiveUnit(unit);

        unit.setName("UP B");
        unit.setAreaHectares(75.0);
        unit.setLocation(new GeoPoint(-23.5, -46.6));

        assertEquals("UP B", unit.getName());
        assertEquals(75.0, unit.getAreaHectares(), 0.0001);
        assertEquals(farm, unit.getFarm());
        assertNotNull(unit.getLocation());
        assertEquals(-23.5, unit.getLocation().latitude(), 0.0001);
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            ProductiveUnit unit = new ProductiveUnit("1", "UP A");
            unit.setName("UP C");
            assertEquals("UP D", unit.getName());
        });
    }
}
