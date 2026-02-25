package com.suzano.core.geo;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe GeoUtils.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class GeoUtilsTest {

    private static final GeoPoint SAO_PAULO = new GeoPoint(-23.5505, -46.6333);
    private static final GeoPoint RIO_DE_JANEIRO = new GeoPoint(-22.9068, -43.1729);
    private static final GeoPoint BRASILIA = new GeoPoint(-15.7801, -47.9292);

    @Test
    void constantsAreDefined() {
        assertEquals(6371.0, GeoUtils.EARTH_RADIUS_KM, 0.0001);
        assertEquals(111.32, GeoUtils.DEG_TO_KM, 0.0001);
    }

    @Test
    void fastDistanceWithGeoPointsSuccess() {
        double distance = GeoUtils.fastDistance(SAO_PAULO, RIO_DE_JANEIRO);

        assertTrue(distance > 350 && distance < 400);
    }

    @Test
    void fastDistanceWithCoordinatesSuccess() {
        double distance = GeoUtils.fastDistance(
            SAO_PAULO.latitude(), SAO_PAULO.longitude(),
            RIO_DE_JANEIRO.latitude(), RIO_DE_JANEIRO.longitude()
        );

        assertTrue(distance > 350 && distance < 400);
    }

    @Test
    void fastDistanceSamePointIsZero() {
        double distance = GeoUtils.fastDistance(SAO_PAULO, SAO_PAULO);

        assertEquals(0.0, distance, 0.0001);
    }

    @Test
    void haversineWithGeoPointsSuccess() {
        double distance = GeoUtils.haversine(SAO_PAULO, RIO_DE_JANEIRO);

        assertTrue(distance > 350 && distance < 400);
    }

    @Test
    void haversineWithCoordinatesSuccess() {
        double distance = GeoUtils.haversine(
            SAO_PAULO.latitude(), SAO_PAULO.longitude(),
            RIO_DE_JANEIRO.latitude(), RIO_DE_JANEIRO.longitude()
        );

        assertTrue(distance > 350 && distance < 400);
    }

    @Test
    void haversineSamePointIsZero() {
        double distance = GeoUtils.haversine(SAO_PAULO, SAO_PAULO);

        assertEquals(0.0, distance, 0.0001);
    }

    @Test
    void fastDistanceAndHaversineAreClose() {
        double fast = GeoUtils.fastDistance(SAO_PAULO, RIO_DE_JANEIRO);
        double precise = GeoUtils.haversine(SAO_PAULO, RIO_DE_JANEIRO);

        double percentDiff = Math.abs(fast - precise) / precise * 100;
        assertTrue(percentDiff < 5.0);
    }

    @Test
    void bearingNorthIsZero() {
        GeoPoint south = new GeoPoint(-24.0, -46.0);
        GeoPoint north = new GeoPoint(-23.0, -46.0);

        double bearing = GeoUtils.bearing(south, north);

        assertTrue(bearing < 1 || bearing > 359);
    }

    @Test
    void bearingEastIs90() {
        GeoPoint west = new GeoPoint(-23.0, -47.0);
        GeoPoint east = new GeoPoint(-23.0, -46.0);

        double bearing = GeoUtils.bearing(west, east);

        assertTrue(bearing > 85 && bearing < 95);
    }

    @Test
    void bearingSouthIs180() {
        GeoPoint north = new GeoPoint(-23.0, -46.0);
        GeoPoint south = new GeoPoint(-24.0, -46.0);

        double bearing = GeoUtils.bearing(north, south);

        assertTrue(bearing > 175 && bearing < 185);
    }

    @Test
    void bearingWestIs270() {
        GeoPoint east = new GeoPoint(-23.0, -46.0);
        GeoPoint west = new GeoPoint(-23.0, -47.0);

        double bearing = GeoUtils.bearing(east, west);

        assertTrue(bearing > 265 && bearing < 275);
    }

    @Test
    void destinationNorthSuccess() {
        GeoPoint start = new GeoPoint(0.0, 0.0);
        GeoPoint destination = GeoUtils.destination(start, 0.0, 111.32);

        assertTrue(destination.latitude() > 0.9 && destination.latitude() < 1.1);
        assertEquals(0.0, destination.longitude(), 0.1);
    }

    @Test
    void destinationEastSuccess() {
        GeoPoint start = new GeoPoint(0.0, 0.0);
        GeoPoint destination = GeoUtils.destination(start, 90.0, 111.32);

        assertEquals(0.0, destination.latitude(), 0.1);
        assertTrue(destination.longitude() > 0.9 && destination.longitude() < 1.1);
    }

    @Test
    void destinationPreservesAltitude() {
        GeoPoint start = new GeoPoint(0.0, 0.0, 500.0);
        GeoPoint destination = GeoUtils.destination(start, 45.0, 100.0);

        assertEquals(500.0, destination.altitude(), 0.0001);
    }

    @Test
    void midpointSuccess() {
        GeoPoint midpoint = GeoUtils.midpoint(SAO_PAULO, RIO_DE_JANEIRO);

        assertTrue(midpoint.latitude() > SAO_PAULO.latitude());
        assertTrue(midpoint.latitude() < RIO_DE_JANEIRO.latitude());
        assertTrue(midpoint.longitude() > SAO_PAULO.longitude());
        assertTrue(midpoint.longitude() < RIO_DE_JANEIRO.longitude());
    }

    @Test
    void midpointAveragesAltitude() {
        GeoPoint p1 = new GeoPoint(-23.0, -46.0, 100.0);
        GeoPoint p2 = new GeoPoint(-22.0, -45.0, 300.0);

        GeoPoint midpoint = GeoUtils.midpoint(p1, p2);

        assertEquals(200.0, midpoint.altitude(), 0.0001);
    }

    @Test
    void midpointIsEquidistant() {
        GeoPoint midpoint = GeoUtils.midpoint(SAO_PAULO, RIO_DE_JANEIRO);

        double dist1 = GeoUtils.haversine(SAO_PAULO, midpoint);
        double dist2 = GeoUtils.haversine(midpoint, RIO_DE_JANEIRO);

        assertEquals(dist1, dist2, 1.0);
    }

    @Test
    void isInBoundingBoxSuccess() {
        assertTrue(GeoUtils.isInBoundingBox(SAO_PAULO, -25.0, -22.0, -48.0, -45.0));
        assertFalse(GeoUtils.isInBoundingBox(BRASILIA, -25.0, -22.0, -48.0, -45.0));
    }

    @Test
    void isInBoundingBoxEdgeCases() {
        GeoPoint point = new GeoPoint(-23.0, -46.0);

        assertTrue(GeoUtils.isInBoundingBox(point, -23.0, -23.0, -46.0, -46.0));
        assertTrue(GeoUtils.isInBoundingBox(point, -24.0, -22.0, -47.0, -45.0));
    }

    @Test
    void boundingBoxSuccess() {
        GeoPoint[] points = { SAO_PAULO, RIO_DE_JANEIRO, BRASILIA };

        double[] bbox = GeoUtils.boundingBox(points, 0.0);

        assertEquals(-23.5505, bbox[0], 0.0001);
        assertEquals(-15.7801, bbox[1], 0.0001);
        assertEquals(-47.9292, bbox[2], 0.0001);
        assertEquals(-43.1729, bbox[3], 0.0001);
    }

    @Test
    void boundingBoxWithPadding() {
        GeoPoint[] points = { SAO_PAULO };

        double[] bboxNoPadding = GeoUtils.boundingBox(points, 0.0);
        double[] bboxWithPadding = GeoUtils.boundingBox(points, 10.0);

        assertTrue(bboxWithPadding[0] < bboxNoPadding[0]);
        assertTrue(bboxWithPadding[1] > bboxNoPadding[1]);
        assertTrue(bboxWithPadding[2] < bboxNoPadding[2]);
        assertTrue(bboxWithPadding[3] > bboxNoPadding[3]);
    }

    @Test
    void boundingBoxEmptyArrayThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            GeoUtils.boundingBox(new GeoPoint[0], 0.0);
        });
    }

    @Test
    void boundingBoxNullArrayThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            GeoUtils.boundingBox(null, 0.0);
        });
    }
}
