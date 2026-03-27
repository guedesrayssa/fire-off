package com.suzano.core.domain.resource;

import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para a classe DynamicResourceCluster.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class DynamicResourceClusterTest {

    private static final GeoPoint CENTROID = new GeoPoint(-23.5505, -46.6333);
    private static final GeoPoint DESTINATION = new GeoPoint(-22.9068, -43.1729);

    @Test
    void constructorFullSuccess() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            "cluster-1",
            ResourceType.WATER_TRUCK,
            CENTROID,
            5,
            70.0,
            10.0
        );

        assertEquals("cluster-1", cluster.getId());
        assertEquals(ResourceType.WATER_TRUCK, cluster.getType());
        assertEquals(CENTROID, cluster.getCentroid());
        assertEquals(5, cluster.getResourceCount());
        assertEquals(70.0, cluster.getAverageSpeedKmh(), 0.0001);
        assertEquals(10.0, cluster.getAverageMobilizationTimeMinutes(), 0.0001);
    }

    @Test
    void constructorWithAutoIdSuccess() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            ResourceType.UTILITY_VEHICLE,
            CENTROID,
            3,
            40.0,
            20.0
        );

        assertNotNull(cluster.getId());
        assertFalse(cluster.getId().isEmpty());
        assertEquals(ResourceType.UTILITY_VEHICLE, cluster.getType());
        assertEquals(3, cluster.getResourceCount());
    }

    @Test
    void constructorWithDefaultParamsSuccess() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            ResourceType.AIRPLANE,
            CENTROID,
            2
        );

        assertNotNull(cluster.getId());
        assertEquals(ResourceType.AIRPLANE, cluster.getType());
        assertEquals(2, cluster.getResourceCount());
        assertEquals(ResourceType.AIRPLANE.getAverageSpeedKmh(), cluster.getAverageSpeedKmh(), 0.0001);
        assertEquals(ResourceType.AIRPLANE.getMobilizationTimeMinutes(), cluster.getAverageMobilizationTimeMinutes(), 0.0001);
    }

    @Test
    void constructorNullIdThrows() {
        assertThrows(NullPointerException.class, () -> {
            new DynamicResourceCluster(null, ResourceType.WATER_TRUCK, CENTROID, 5, 70.0, 10.0);
        });
    }

    @Test
    void constructorNullTypeThrows() {
        assertThrows(NullPointerException.class, () -> {
            new DynamicResourceCluster("1", null, CENTROID, 5, 70.0, 10.0);
        });
    }

    @Test
    void constructorNullCentroidThrows() {
        assertThrows(NullPointerException.class, () -> {
            new DynamicResourceCluster("1", ResourceType.WATER_TRUCK, null, 5, 70.0, 10.0);
        });
    }

    @Test
    void constructorZeroResourceCountThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DynamicResourceCluster("1", ResourceType.WATER_TRUCK, CENTROID, 0, 70.0, 10.0);
        });
    }

    @Test
    void constructorNegativeResourceCountThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DynamicResourceCluster("1", ResourceType.WATER_TRUCK, CENTROID, -1, 70.0, 10.0);
        });
    }

    @Test
    void constructorZeroSpeedThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DynamicResourceCluster("1", ResourceType.WATER_TRUCK, CENTROID, 5, 0.0, 10.0);
        });
    }

    @Test
    void constructorNegativeSpeedThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DynamicResourceCluster("1", ResourceType.WATER_TRUCK, CENTROID, 5, -10.0, 10.0);
        });
    }

    @Test
    void constructorNegativeMobilizationTimeThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            new DynamicResourceCluster("1", ResourceType.WATER_TRUCK, CENTROID, 5, 70.0, -5.0);
        });
    }

    @Test
    void getCapacityEqualsResourceCount() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            ResourceType.WATER_TRUCK,
            CENTROID,
            7
        );

        assertEquals(cluster.getResourceCount(), cluster.getCapacity());
        assertEquals(7, cluster.getCapacity());
    }

    @Test
    void distanceToSuccess() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            ResourceType.WATER_TRUCK,
            CENTROID,
            5
        );

        double distance = cluster.distanceTo(DESTINATION);

        assertTrue(distance > 350 && distance < 400);
    }

    @Test
    void estimateResponseTimeMinutesSuccess() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            "cluster-1",
            ResourceType.WATER_TRUCK,
            CENTROID,
            5,
            60.0,
            15.0
        );

        GeoPoint nearbyDestination = new GeoPoint(-23.5600, -46.6400);
        double distance = cluster.distanceTo(nearbyDestination);
        double expectedTravelTime = (distance / 60.0) * 60.0;
        double expectedTotalTime = 15.0 + expectedTravelTime;

        double actualTime = cluster.estimateResponseTimeMinutes(nearbyDestination);

        assertEquals(expectedTotalTime, actualTime, 0.1);
    }

    @Test
    void estimateResponseTimeIncludesMobilization() {
        DynamicResourceCluster clusterFast = new DynamicResourceCluster(
            "fast",
            ResourceType.AIRPLANE,
            CENTROID,
            1,
            250.0,
            5.0
        );

        DynamicResourceCluster clusterSlow = new DynamicResourceCluster(
            "slow",
            ResourceType.AIRPLANE,
            CENTROID,
            1,
            250.0,
            30.0
        );

        double timeFast = clusterFast.estimateResponseTimeMinutes(DESTINATION);
        double timeSlow = clusterSlow.estimateResponseTimeMinutes(DESTINATION);

        assertEquals(25.0, timeSlow - timeFast, 0.1);
    }

    @Test
    void canReachWithinSuccess() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            "cluster-1",
            ResourceType.AIRPLANE,
            CENTROID,
            2,
            250.0,
            10.0
        );

        GeoPoint nearbyDestination = new GeoPoint(-23.5600, -46.6400);

        assertTrue(cluster.canReachWithin(nearbyDestination, 60.0));
        assertTrue(cluster.canReachWithin(nearbyDestination, 15.0));
    }

    @Test
    void canReachWithinFalseForDistantPoint() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            "cluster-1",
            ResourceType.UTILITY_VEHICLE,
            CENTROID,
            5,
            40.0,
            20.0
        );

        assertFalse(cluster.canReachWithin(DESTINATION, 60.0));
    }

    @Test
    void canReachWithinEdgeCase() {
        DynamicResourceCluster cluster = new DynamicResourceCluster(
            "cluster-1",
            ResourceType.WATER_TRUCK,
            CENTROID,
            3,
            60.0,
            0.0
        );

        GeoPoint destination = new GeoPoint(-23.5505, -46.6333);

        assertTrue(cluster.canReachWithin(destination, 0.0));
    }

    @Test
    void differentResourceTypesHaveDifferentSpeeds() {
        DynamicResourceCluster brigade = new DynamicResourceCluster(ResourceType.UTILITY_VEHICLE, CENTROID, 5);
        DynamicResourceCluster truck = new DynamicResourceCluster(ResourceType.WATER_TRUCK, CENTROID, 5);
        DynamicResourceCluster aircraft = new DynamicResourceCluster(ResourceType.AIRPLANE, CENTROID, 5);

        assertTrue(brigade.getAverageSpeedKmh() < truck.getAverageSpeedKmh());
        assertTrue(truck.getAverageSpeedKmh() < aircraft.getAverageSpeedKmh());
    }
}
