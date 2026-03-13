package com.suzano.core.domain.organization;

import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para a classe Nucleus.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class NucleusTest {

    @Test
    void constructorWithIdSuccess() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");

        assertEquals(1, nucleus.getId());
        assertEquals("Nucleo A", nucleus.getName());
        assertNotNull(nucleus.getFarms());
        assertTrue(nucleus.getFarms().isEmpty());
        assertNull(nucleus.getForestUnit());
        assertNull(nucleus.getCenterLocation());
        assertEquals(0.0, nucleus.getCoverageRadiusKm());
    }

    @Test
    void constructorWithAutoIdSuccess() {
        Nucleus nucleus = new Nucleus("Nucleo B");

        assertTrue(nucleus.getId() > 0 || nucleus.getId() == 0); // Random ID
        assertEquals("Nucleo B", nucleus.getName());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Nucleus nucleus = new Nucleus(1, "Nucleo A");
            assertEquals("Nucleo B", nucleus.getName());
        });
    }

    @Test
    void constructorFailsWithNullName() {
        assertThrows(NullPointerException.class, () -> {
            new Nucleus(1, null);
        });
    }

    @Test
    void gettersSuccess() {
        Nucleus nucleus = new Nucleus(2, "Nucleo B");

        assertEquals(2, nucleus.getId());
        assertEquals("Nucleo B", nucleus.getName());
        assertTrue(nucleus.getFarms().isEmpty());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Nucleus nucleus = new Nucleus(2, "Nucleo B");
            assertEquals(3, nucleus.getId());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit unit = new ForestUnit(1, "UF Norte", "SP");
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm = new Farm(1, "Fazenda A");

        unit.addNucleus(nucleus);
        nucleus.setName("Nucleo B");
        nucleus.setCenterLocation(new GeoPoint(-23.5, -46.6));
        nucleus.setCoverageRadiusKm(50.0);
        nucleus.addFarm(farm);

        assertEquals("Nucleo B", nucleus.getName());
        assertEquals(unit, nucleus.getForestUnit());
        assertEquals(1, nucleus.getFarms().size());
        assertEquals(farm, nucleus.getFarms().get(0));
        assertEquals(-23.5, nucleus.getCenterLocation().latitude(), 0.0001);
        assertEquals(50.0, nucleus.getCoverageRadiusKm(), 0.0001);
    }

    @Test
    void setNameFailsWithNull() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        assertThrows(NullPointerException.class, () -> {
            nucleus.setName(null);
        });
    }

    @Test
    void setCoverageRadiusFailsWithNegative() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        assertThrows(IllegalArgumentException.class, () -> {
            nucleus.setCoverageRadiusKm(-10.0);
        });
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Nucleus nucleus = new Nucleus(1, "Nucleo A");
            nucleus.setName("Nucleo C");
            assertEquals("Nucleo D", nucleus.getName());
        });
    }

    @Test
    void addFarmSuccess() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm1 = new Farm(1, "Fazenda A");
        Farm farm2 = new Farm(2, "Fazenda B");

        nucleus.addFarm(farm1);
        nucleus.addFarm(farm2);

        assertEquals(2, nucleus.getFarms().size());
        assertEquals(nucleus, farm1.getNucleus());
        assertEquals(nucleus, farm2.getNucleus());
    }

    @Test
    void addFarmFailsWithNull() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        assertThrows(NullPointerException.class, () -> {
            nucleus.addFarm(null);
        });
    }

    @Test
    void findFarmByNameSuccess() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm1 = new Farm(1, "Fazenda A");
        Farm farm2 = new Farm(2, "Fazenda B");

        nucleus.addFarm(farm1);
        nucleus.addFarm(farm2);

        assertEquals(farm1, nucleus.findFarmByName("Fazenda A"));
        assertEquals(farm2, nucleus.findFarmByName("Fazenda B"));
        assertNull(nucleus.findFarmByName("Fazenda C"));
    }

    @Test
    void getTotalAreaHectaresSuccess() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm1 = new Farm(1, "Fazenda A");
        Farm farm2 = new Farm(2, "Fazenda B");

        farm1.setAreaHectares(100.0);
        farm2.setAreaHectares(200.0);

        nucleus.addFarm(farm1);
        nucleus.addFarm(farm2);

        assertEquals(300.0, nucleus.getTotalAreaHectares(), 0.0001);
    }

    @Test
    void getTotalProductiveUnitCountSuccess() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        Farm farm1 = new Farm(1, "Fazenda A");
        Farm farm2 = new Farm(2, "Fazenda B");

        ProductiveUnit up1 = new ProductiveUnit("UP 1");
        ProductiveUnit up2 = new ProductiveUnit("UP 2");
        ProductiveUnit up3 = new ProductiveUnit("UP 3");

        farm1.addProductiveUnit(up1);
        farm2.addProductiveUnit(up2);
        farm2.addProductiveUnit(up3);

        nucleus.addFarm(farm1);
        nucleus.addFarm(farm2);

        assertEquals(3, nucleus.getTotalProductiveUnitCount());
    }

    @Test
    void isWithinCoverageSuccess() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        nucleus.setCenterLocation(new GeoPoint(-23.5, -46.6));
        nucleus.setCoverageRadiusKm(100.0);

        GeoPoint nearbyPoint = new GeoPoint(-23.6, -46.7); // Near
        GeoPoint farPoint = new GeoPoint(-20.0, -40.0); // Far

        assertTrue(nucleus.isWithinCoverage(nearbyPoint));
        assertFalse(nucleus.isWithinCoverage(farPoint));
    }

    @Test
    void isWithinCoverageFalseWhenNoCenterOrRadius() {
        Nucleus nucleus = new Nucleus(1, "Nucleo A");
        GeoPoint point = new GeoPoint(-23.5, -46.6);

        assertFalse(nucleus.isWithinCoverage(point)); // No center location

        nucleus.setCenterLocation(new GeoPoint(-23.5, -46.6));
        assertFalse(nucleus.isWithinCoverage(point)); // No coverage radius
    }

    @Test
    void equalsAndHashCodeSuccess() {
        Nucleus nucleus1 = new Nucleus(1, "Nucleo A");
        Nucleus nucleus2 = new Nucleus(1, "Nucleo B");
        Nucleus nucleus3 = new Nucleus(2, "Nucleo A");

        assertEquals(nucleus1, nucleus2); // Same ID = equal
        assertEquals(nucleus1.hashCode(), nucleus2.hashCode());
        assertNotEquals(nucleus1, nucleus3);
    }
}
