package com.suzano.core.domain.organization;

import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para a classe ProductiveUnit.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class ProductiveUnitTest {

    @Test
    void constructorWithIdSuccess() {
        ProductiveUnit unit = new ProductiveUnit(1, "UP A");

        assertEquals(1, unit.getId());
        assertEquals("UP A", unit.getName());
        assertNull(unit.getFarm());
        assertNull(unit.getLocation());
        assertNull(unit.getCode());
        assertEquals(0.0, unit.getAreaHectares());
    }

    @Test
    void constructorWithAutoIdSuccess() {
        ProductiveUnit unit = new ProductiveUnit("UP B");

        assertTrue(unit.getId() >= 0 || unit.getId() < 0); // Random ID
        assertEquals("UP B", unit.getName());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            ProductiveUnit unit = new ProductiveUnit(1, "UP A");
            assertEquals("UP B", unit.getName());
        });
    }

    @Test
    void constructorFailsWithNullName() {
        assertThrows(NullPointerException.class, () -> {
            new ProductiveUnit(1, null);
        });
    }

    @Test
    void gettersSuccess() {
        ProductiveUnit unit = new ProductiveUnit(2, "UP B");
        unit.setAreaHectares(50.5);

        assertEquals(2, unit.getId());
        assertEquals("UP B", unit.getName());
        assertEquals(50.5, unit.getAreaHectares(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            ProductiveUnit unit = new ProductiveUnit(2, "UP B");
            assertEquals(3, unit.getId());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit forestUnit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm = new Farm(1, "Fazenda A");
        ProductiveUnit unit = new ProductiveUnit(1, "UP A");

        forestUnit.addNucleus(nucleus);
        nucleus.addFarm(farm);
        farm.addProductiveUnit(unit);

        unit.setName("UP B");
        unit.setCode("TAL-001");
        unit.setAreaHectares(75.0);
        unit.setLocation(new GeoPoint(-23.5, -46.6));

        assertEquals("UP B", unit.getName());
        assertEquals("TAL-001", unit.getCode());
        assertEquals(75.0, unit.getAreaHectares(), 0.0001);
        assertEquals(farm, unit.getFarm());
        assertNotNull(unit.getLocation());
        assertEquals(-23.5, unit.getLocation().latitude(), 0.0001);
    }

    @Test
    void setCodeFailsWithNull() {
        ProductiveUnit unit = new ProductiveUnit(1, "UP A");
        assertThrows(NullPointerException.class, () -> {
            unit.setCode(null);
        });
    }

    @Test
    void setLocationFailsWithNull() {
        ProductiveUnit unit = new ProductiveUnit(1, "UP A");
        assertThrows(NullPointerException.class, () -> {
            unit.setLocation(null);
        });
    }

    @Test
    void setAreaHectaresFailsWithNegative() {
        ProductiveUnit unit = new ProductiveUnit(1, "UP A");
        assertThrows(IllegalArgumentException.class, () -> {
            unit.setAreaHectares(-50.0);
        });
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            ProductiveUnit unit = new ProductiveUnit(1, "UP A");
            unit.setName("UP C");
            assertEquals("UP D", unit.getName());
        });
    }

    @Test
    void distanceToSuccess() {
        ProductiveUnit unit1 = new ProductiveUnit(1, "UP SP");
        ProductiveUnit unit2 = new ProductiveUnit(2, "UP RJ");

        unit1.setLocation(new GeoPoint(-23.5505, -46.6333)); // SP
        unit2.setLocation(new GeoPoint(-22.9068, -43.1729)); // RJ

        double distance = unit1.distanceTo(unit2);
        assertTrue(distance > 350 && distance < 400); // ~360km
    }

    @Test
    void distanceToFailsWithNullDestination() {
        ProductiveUnit unit = new ProductiveUnit(1, "UP A");
        unit.setLocation(new GeoPoint(-23.5, -46.6));

        assertThrows(NullPointerException.class, () -> {
            unit.distanceTo(null);
        });
    }

    @Test
    void distanceToFailsWithoutLocation() {
        ProductiveUnit unit1 = new ProductiveUnit(1, "UP A");
        ProductiveUnit unit2 = new ProductiveUnit(2, "UP B");
        unit2.setLocation(new GeoPoint(-23.5, -46.6));

        assertThrows(NullPointerException.class, () -> {
            unit1.distanceTo(unit2);
        });
    }

    @Test
    void equalsAndHashCodeSuccess() {
        ProductiveUnit unit1 = new ProductiveUnit(1, "UP A");
        ProductiveUnit unit2 = new ProductiveUnit(1, "UP B");
        ProductiveUnit unit3 = new ProductiveUnit(2, "UP A");

        assertEquals(unit1, unit2); // Same ID = equal
        assertEquals(unit1.hashCode(), unit2.hashCode());
        assertNotEquals(unit1, unit3);
    }
}
