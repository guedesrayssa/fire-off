package com.suzano.core.domain.fire;

import static org.junit.jupiter.api.Assertions.*;

import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.organization.ForestUnit;
import com.suzano.core.domain.organization.Nucleus;
import com.suzano.core.domain.organization.ProductiveUnit;
import com.suzano.core.enums.FireStatus;
import com.suzano.core.enums.FireType;
import com.suzano.core.enums.IncidentLevel;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe FireSpot.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class FireSpotTest {

    @Test
    void constructorSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireSpot fireSpot = new FireSpot("1", location);

        assertEquals("1", fireSpot.getId());
        assertEquals(-23.5, fireSpot.getLocation().latitude(), 0.0001);
        assertEquals(-46.6, fireSpot.getLocation().longitude(), 0.0001);
        assertEquals(FireStatus.DETECTED, fireSpot.getStatus());
        assertEquals(IncidentLevel.LOW, fireSpot.getLevel());
        assertEquals(FireType.SURFACE, fireSpot.getFireType());
        assertNotNull(fireSpot.getDetectedAt());
        assertNull(fireSpot.getProductiveUnit());
        assertNotNull(fireSpot.getAssignedResources());
        assertTrue(fireSpot.getAssignedResources().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            FireSpot fireSpot = new FireSpot("1", location);
            assertEquals(FireStatus.IN_RESPONSE, fireSpot.getStatus());
        });
    }

    @Test
    void gettersSuccess() {
        GeoPoint location = new GeoPoint(-10.0, -40.0);
        FireSpot fireSpot = new FireSpot("2", location);
        fireSpot.setEstimatedAreaHectares(50.0);
        fireSpot.setIntensityKwPerMeter(1500.0);

        assertEquals("2", fireSpot.getId());
        assertEquals(-10.0, fireSpot.getLocation().latitude(), 0.0001);
        assertEquals(-40.0, fireSpot.getLocation().longitude(), 0.0001);
        assertEquals(50.0, fireSpot.getEstimatedAreaHectares(), 0.0001);
        assertEquals(1500.0, fireSpot.getIntensityKwPerMeter(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-10.0, -40.0);
            FireSpot fireSpot = new FireSpot("2", location);
            assertEquals(-11.0, fireSpot.getLocation().latitude(), 0.0001);
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit forestUnit = new ForestUnit("1", "UF Norte", "SP");
        Nucleus nucleus = new Nucleus("1", "Nucleo A");
        Farm farm = new Farm("1", "Fazenda A");
        ProductiveUnit productiveUnit = new ProductiveUnit("1", "UP A");

        forestUnit.addNucleus(nucleus);
        nucleus.addFarm(farm);
        farm.addProductiveUnit(productiveUnit);

        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireSpot fireSpot = new FireSpot("1", location);

        fireSpot.setLocation(new GeoPoint(-24.0, -47.0));
        fireSpot.setFireType(FireType.CROWN);
        fireSpot.setLevel(IncidentLevel.HIGH);
        fireSpot.setEstimatedAreaHectares(100.0);
        fireSpot.setIntensityKwPerMeter(2000.0);
        fireSpot.setProductiveUnit(productiveUnit);
        fireSpot.setNotes("Foco de alta intensidade");

        assertEquals(-24.0, fireSpot.getLocation().latitude(), 0.0001);
        assertEquals(-47.0, fireSpot.getLocation().longitude(), 0.0001);
        assertEquals(FireType.CROWN, fireSpot.getFireType());
        assertEquals(IncidentLevel.HIGH, fireSpot.getLevel());
        assertEquals(100.0, fireSpot.getEstimatedAreaHectares(), 0.0001);
        assertEquals(2000.0, fireSpot.getIntensityKwPerMeter(), 0.0001);
        assertEquals(productiveUnit, fireSpot.getProductiveUnit());
        assertEquals("Foco de alta intensidade", fireSpot.getNotes());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            FireSpot fireSpot = new FireSpot("1", location);
            fireSpot.setFireType(FireType.GROUND);
            assertEquals(FireType.SURFACE, fireSpot.getFireType());
        });
    }
}
