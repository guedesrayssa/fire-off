package com.suzano.core.domain.resource;

import static org.junit.jupiter.api.Assertions.*;

import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe BaseStation.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class BaseStationTest {

    @Test
    void constructorSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        BaseStation station = new BaseStation("1", location);

        assertEquals("1", station.getId());
        assertEquals(-23.5, station.getLocation().latitude(), 0.0001);
        assertEquals(-46.6, station.getLocation().longitude(), 0.0001);
        assertTrue(station.isActive());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            BaseStation station = new BaseStation("1", location);
            assertEquals("2", station.getId());
        });
    }

    @Test
    void gettersSuccess() {
        GeoPoint location = new GeoPoint(-10.0, -40.0);
        BaseStation station = new BaseStation("2", location);

        assertEquals("2", station.getId());
        assertEquals(-10.0, station.getLocation().latitude(), 0.0001);
        assertEquals(-40.0, station.getLocation().longitude(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-10.0, -40.0);
            BaseStation station = new BaseStation("2", location);
            assertEquals(-11.0, station.getLocation().latitude(), 0.0001);
        });
    }

    @Test
    void settersSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        BaseStation station = new BaseStation("1", location);

        station.setName("Base Alpha");
        station.setLocation(new GeoPoint(-24.0, -47.0));
        station.setCoverageRadiusKm(50.0);
        station.setActive(true);
        station.setNotes("Base principal");

        assertEquals("Base Alpha", station.getName());
        assertEquals(-24.0, station.getLocation().latitude(), 0.0001);
        assertEquals(-47.0, station.getLocation().longitude(), 0.0001);
        assertEquals(50.0, station.getCoverageRadiusKm(), 0.0001);
        assertTrue(station.isActive());
        assertEquals("Base principal", station.getNotes());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            BaseStation station = new BaseStation("1", location);
            station.setName("Base B");
            assertEquals("Base C", station.getName());
        });
    }
}
