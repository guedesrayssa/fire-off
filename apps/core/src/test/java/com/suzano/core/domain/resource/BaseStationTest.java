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
    void constructorWithIdSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        BaseStation station = new BaseStation("station-1", location);

        assertEquals("station-1", station.getId());
        assertEquals(-23.5, station.getLocation().latitude(), 0.0001);
        assertEquals(-46.6, station.getLocation().longitude(), 0.0001);
        assertNull(station.getName());
    }

    @Test
    void constructorWithAutoIdSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        BaseStation station = new BaseStation(location);

        assertNotNull(station.getId());
        assertFalse(station.getId().isEmpty());
        assertEquals(location, station.getLocation());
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
    void constructorFailsWithNullId() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        assertThrows(NullPointerException.class, () -> {
            new BaseStation(null, location);
        });
    }

    @Test
    void constructorFailsWithNullLocation() {
        assertThrows(NullPointerException.class, () -> {
            new BaseStation("id", null);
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

        assertEquals("Base Alpha", station.getName());
        assertEquals(-24.0, station.getLocation().latitude(), 0.0001);
        assertEquals(-47.0, station.getLocation().longitude(), 0.0001);
    }

    @Test
    void setLocationFailsWithNull() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        BaseStation station = new BaseStation("1", location);

        assertThrows(NullPointerException.class, () -> {
            station.setLocation(null);
        });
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

    @Test
    void distanceToSuccess() {
        GeoPoint spLocation = new GeoPoint(-23.5505, -46.6333); // Sao Paulo
        GeoPoint rjLocation = new GeoPoint(-22.9068, -43.1729); // Rio de Janeiro

        BaseStation station = new BaseStation("sp-base", spLocation);

        double distance = station.distanceTo(rjLocation);
        assertTrue(distance > 350 && distance < 400); // ~360km entre SP e RJ
    }

    @Test
    void equalsAndHashCodeSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        BaseStation station1 = new BaseStation("same-id", location);
        BaseStation station2 = new BaseStation("same-id", new GeoPoint(-10.0, -40.0));
        BaseStation station3 = new BaseStation("different-id", location);

        assertEquals(station1, station2); // Same ID = equal
        assertEquals(station1.hashCode(), station2.hashCode());
        assertNotEquals(station1, station3);
    }
}
