package com.suzano.core.geo;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para a classe GeoPoint.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class GeoPointTest {

    @Test
    void constructorWithAltitudeSuccess() {
        GeoPoint point = new GeoPoint(-23.5505, -46.6333, 760.0);

        assertEquals(-23.5505, point.latitude(), 0.0001);
        assertEquals(-46.6333, point.longitude(), 0.0001);
        assertEquals(760.0, point.altitude(), 0.0001);
    }

    @Test
    void constructorWithoutAltitudeSuccess() {
        GeoPoint point = new GeoPoint(-23.5505, -46.6333);

        assertEquals(-23.5505, point.latitude(), 0.0001);
        assertEquals(-46.6333, point.longitude(), 0.0001);
        assertEquals(0.0, point.altitude(), 0.0001);
    }

    @Test
    void constructorInvalidLatitudeThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            new GeoPoint(-91.0, -46.6333);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new GeoPoint(91.0, -46.6333);
        });
    }

    @Test
    void constructorInvalidLongitudeThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            new GeoPoint(-23.5505, -181.0);
        });

        assertThrows(IllegalArgumentException.class, () -> {
            new GeoPoint(-23.5505, 181.0);
        });
    }

    @Test
    void distanceToSuccess() {
        GeoPoint saoPaulo = new GeoPoint(-23.5505, -46.6333);
        GeoPoint rio = new GeoPoint(-22.9068, -43.1729);

        double distance = saoPaulo.distanceTo(rio);

        assertTrue(distance > 350 && distance < 400);
    }

    @Test
    void distanceToSamePointIsZero() {
        GeoPoint point = new GeoPoint(-23.5505, -46.6333);

        assertEquals(0.0, point.distanceTo(point), 0.0001);
    }

    @Test
    void preciseDistanceToSuccess() {
        GeoPoint saoPaulo = new GeoPoint(-23.5505, -46.6333);
        GeoPoint rio = new GeoPoint(-22.9068, -43.1729);

        double distance = saoPaulo.preciseDistanceTo(rio);

        assertTrue(distance > 350 && distance < 400);
    }

    @Test
    void altitudeDifferenceToSuccess() {
        GeoPoint baixo = new GeoPoint(-23.5505, -46.6333, 100.0);
        GeoPoint alto = new GeoPoint(-22.9068, -43.1729, 500.0);

        assertEquals(400.0, baixo.altitudeDifferenceTo(alto), 0.0001);
        assertEquals(-400.0, alto.altitudeDifferenceTo(baixo), 0.0001);
    }

    @Test
    void withAltitudeSuccess() {
        GeoPoint original = new GeoPoint(-23.5505, -46.6333, 100.0);
        GeoPoint updated = original.withAltitude(500.0);

        assertEquals(original.latitude(), updated.latitude(), 0.0001);
        assertEquals(original.longitude(), updated.longitude(), 0.0001);
        assertEquals(500.0, updated.altitude(), 0.0001);
        assertEquals(100.0, original.altitude(), 0.0001);
    }

    @Test
    void isWithinSuccess() {
        GeoPoint saoPaulo = new GeoPoint(-23.5505, -46.6333);
        GeoPoint nearby = new GeoPoint(-23.5600, -46.6400);
        GeoPoint rio = new GeoPoint(-22.9068, -43.1729);

        assertTrue(saoPaulo.isWithin(nearby, 10.0));
        assertFalse(saoPaulo.isWithin(rio, 10.0));
        assertTrue(saoPaulo.isWithin(rio, 500.0));
    }

    @Test
    void latLonAliasesSuccess() {
        GeoPoint point = new GeoPoint(-23.5505, -46.6333);

        assertEquals(point.latitude(), point.lat(), 0.0001);
        assertEquals(point.longitude(), point.lon(), 0.0001);
    }

    @Test
    void equalsAndHashCodeSuccess() {
        GeoPoint point1 = new GeoPoint(-23.5505, -46.6333, 100.0);
        GeoPoint point2 = new GeoPoint(-23.5505, -46.6333, 100.0);
        GeoPoint point3 = new GeoPoint(-23.5505, -46.6333, 200.0);

        assertEquals(point1, point2);
        assertEquals(point1.hashCode(), point2.hashCode());
        assertNotEquals(point1, point3);
    }

    @Test
    void equalsWithNullAndOtherType() {
        GeoPoint point = new GeoPoint(-23.5505, -46.6333);

        assertNotEquals(point, null);
        assertNotEquals("string", point);
    }
}
