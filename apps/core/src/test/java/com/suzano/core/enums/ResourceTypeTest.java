package com.suzano.core.enums;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para o enum ResourceType.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class ResourceTypeTest {

    @Test
    void allValuesExist() {
        assertEquals(4, ResourceType.values().length);
        assertNotNull(ResourceType.UTILITY_VEHICLE);
        assertNotNull(ResourceType.WATER_TRUCK);
        assertNotNull(ResourceType.VEHICLE_4X4);
        assertNotNull(ResourceType.AIRPLANE);
    }

    @Test
    void displayNamesAreDefined() {
        assertEquals("Brigada", ResourceType.UTILITY_VEHICLE.getDisplayName());
        assertEquals("Caminhão-Pipa", ResourceType.WATER_TRUCK.getDisplayName());
        assertEquals("Veículo 4x4", ResourceType.VEHICLE_4X4.getDisplayName());
        assertEquals("Aeronave", ResourceType.AIRPLANE.getDisplayName());
    }

    @Test
    void speedsArePositive() {
        for (ResourceType type : ResourceType.values()) {
            assertTrue(type.getAverageSpeedKmh() > 0);
        }
    }

    @Test
    void speedsAreReasonable() {
        assertTrue(ResourceType.UTILITY_VEHICLE.getAverageSpeedKmh() < ResourceType.WATER_TRUCK.getAverageSpeedKmh());
        assertTrue(ResourceType.WATER_TRUCK.getAverageSpeedKmh() < ResourceType.AIRPLANE.getAverageSpeedKmh());
    }

    @Test
    void mobilizationTimesAreNonNegative() {
        for (ResourceType type : ResourceType.values()) {
            assertTrue(type.getMobilizationTimeMinutes() >= 0);
        }
    }

    @Test
    void estimateTravelTimeMinutesSuccess() {
        double distance = 100.0;

        double brigadeTime = ResourceType.UTILITY_VEHICLE.estimateTravelTimeMinutes(distance);
        double truckTime = ResourceType.WATER_TRUCK.estimateTravelTimeMinutes(distance);
        double aircraftTime = ResourceType.AIRPLANE.estimateTravelTimeMinutes(distance);

        assertTrue(brigadeTime > truckTime);
        assertTrue(truckTime > aircraftTime);
    }

    @Test
    void estimateTravelTimeIncludesMobilization() {
        double distance = 70.0;
        double truckSpeed = ResourceType.WATER_TRUCK.getAverageSpeedKmh();
        int mobilization = ResourceType.WATER_TRUCK.getMobilizationTimeMinutes();

        double expectedTravelMinutes = (distance / truckSpeed) * 60;
        double expectedTotalMinutes = mobilization + expectedTravelMinutes;

        assertEquals(expectedTotalMinutes, ResourceType.WATER_TRUCK.estimateTravelTimeMinutes(distance), 0.0001);
    }

    @Test
    void estimateTravelTimeZeroDistance() {
        int mobilization = ResourceType.UTILITY_VEHICLE.getMobilizationTimeMinutes();

        assertEquals(mobilization, ResourceType.UTILITY_VEHICLE.estimateTravelTimeMinutes(0.0), 0.0001);
    }

    @Test
    void canReachWithinSuccess() {
        assertTrue(ResourceType.AIRPLANE.canReachWithin(100.0, 60));
        assertTrue(ResourceType.WATER_TRUCK.canReachWithin(50.0, 60));
    }

    @Test
    void canReachWithinFalse() {
        assertFalse(ResourceType.UTILITY_VEHICLE.canReachWithin(100.0, 30));
    }

    @Test
    void canReachWithinEdgeCase() {
        double distance = 0.0;
        int mobilization = ResourceType.WATER_TRUCK.getMobilizationTimeMinutes();

        assertTrue(ResourceType.WATER_TRUCK.canReachWithin(distance, mobilization));
        assertFalse(ResourceType.WATER_TRUCK.canReachWithin(distance, mobilization - 1));
    }

    @Test
    void isGroundBasedSuccess() {
        assertTrue(ResourceType.UTILITY_VEHICLE.isGroundBased());
        assertTrue(ResourceType.WATER_TRUCK.isGroundBased());
        assertTrue(ResourceType.VEHICLE_4X4.isGroundBased());
        assertFalse(ResourceType.AIRPLANE.isGroundBased());
    }

    @Test
    void isAerialSuccess() {
        assertFalse(ResourceType.UTILITY_VEHICLE.isAerial());
        assertFalse(ResourceType.WATER_TRUCK.isAerial());
        assertFalse(ResourceType.VEHICLE_4X4.isAerial());
        assertTrue(ResourceType.AIRPLANE.isAerial());
    }

    @Test
    void groundBasedAndAerialAreMutuallyExclusive() {
        for (ResourceType type : ResourceType.values()) {
            assertNotEquals(type.isGroundBased(), type.isAerial());
        }
    }

    @Test
    void valueOfSuccess() {
        assertEquals(ResourceType.UTILITY_VEHICLE, ResourceType.valueOf("UTILITY_VEHICLE"));
        assertEquals(ResourceType.WATER_TRUCK, ResourceType.valueOf("WATER_TRUCK"));
        assertEquals(ResourceType.VEHICLE_4X4, ResourceType.valueOf("VEHICLE_4X4"));
        assertEquals(ResourceType.AIRPLANE, ResourceType.valueOf("AIRPLANE"));
    }

    @Test
    void valueOfInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            ResourceType.valueOf("INVALID");
        });
    }
}
