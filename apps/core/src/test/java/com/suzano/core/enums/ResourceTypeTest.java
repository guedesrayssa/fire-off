package com.suzano.core.enums;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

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
        assertNotNull(ResourceType.BRIGADE);
        assertNotNull(ResourceType.TRUCK);
        assertNotNull(ResourceType.VEHICLE_4X4);
        assertNotNull(ResourceType.AIRCRAFT);
    }

    @Test
    void displayNamesAreDefined() {
        assertEquals("Brigada", ResourceType.BRIGADE.getDisplayName());
        assertEquals("Caminhão-Pipa", ResourceType.TRUCK.getDisplayName());
        assertEquals("Veículo 4x4", ResourceType.VEHICLE_4X4.getDisplayName());
        assertEquals("Aeronave", ResourceType.AIRCRAFT.getDisplayName());
    }

    @Test
    void speedsArePositive() {
        for (ResourceType type : ResourceType.values()) {
            assertTrue(type.getAverageSpeedKmh() > 0);
        }
    }

    @Test
    void speedsAreReasonable() {
        assertTrue(ResourceType.BRIGADE.getAverageSpeedKmh() < ResourceType.TRUCK.getAverageSpeedKmh());
        assertTrue(ResourceType.TRUCK.getAverageSpeedKmh() < ResourceType.AIRCRAFT.getAverageSpeedKmh());
    }

    @Test
    void mobilizationTimesAreNonNegative() {
        for (ResourceType type : ResourceType.values()) {
            assertTrue(type.getMobilizationTimeMinutes() >= 0);
        }
    }

    @Test
    void distributionRatiosSumToOne() {
        double totalRatio = 0.0;
        for (ResourceType type : ResourceType.values()) {
            totalRatio += type.getDistributionRatio();
        }
        assertEquals(1.0, totalRatio, 0.0001);
    }

    @Test
    void estimateTravelTimeMinutesSuccess() {
        double distance = 100.0;

        double brigadeTime = ResourceType.BRIGADE.estimateTravelTimeMinutes(distance);
        double truckTime = ResourceType.TRUCK.estimateTravelTimeMinutes(distance);
        double aircraftTime = ResourceType.AIRCRAFT.estimateTravelTimeMinutes(distance);

        assertTrue(brigadeTime > truckTime);
        assertTrue(truckTime > aircraftTime);
    }

    @Test
    void estimateTravelTimeIncludesMobilization() {
        double distance = 70.0;
        double truckSpeed = ResourceType.TRUCK.getAverageSpeedKmh();
        int mobilization = ResourceType.TRUCK.getMobilizationTimeMinutes();

        double expectedTravelMinutes = (distance / truckSpeed) * 60;
        double expectedTotalMinutes = mobilization + expectedTravelMinutes;

        assertEquals(expectedTotalMinutes, ResourceType.TRUCK.estimateTravelTimeMinutes(distance), 0.0001);
    }

    @Test
    void estimateTravelTimeZeroDistance() {
        int mobilization = ResourceType.BRIGADE.getMobilizationTimeMinutes();

        assertEquals(mobilization, ResourceType.BRIGADE.estimateTravelTimeMinutes(0.0), 0.0001);
    }

    @Test
    void canReachWithinSuccess() {
        assertTrue(ResourceType.AIRCRAFT.canReachWithin(100.0, 60));
        assertTrue(ResourceType.TRUCK.canReachWithin(50.0, 60));
    }

    @Test
    void canReachWithinFalse() {
        assertFalse(ResourceType.BRIGADE.canReachWithin(100.0, 30));
    }

    @Test
    void canReachWithinEdgeCase() {
        double distance = 0.0;
        int mobilization = ResourceType.TRUCK.getMobilizationTimeMinutes();

        assertTrue(ResourceType.TRUCK.canReachWithin(distance, mobilization));
        assertFalse(ResourceType.TRUCK.canReachWithin(distance, mobilization - 1));
    }

    @Test
    void isGroundBasedSuccess() {
        assertTrue(ResourceType.BRIGADE.isGroundBased());
        assertTrue(ResourceType.TRUCK.isGroundBased());
        assertTrue(ResourceType.VEHICLE_4X4.isGroundBased());
        assertFalse(ResourceType.AIRCRAFT.isGroundBased());
    }

    @Test
    void isAerialSuccess() {
        assertFalse(ResourceType.BRIGADE.isAerial());
        assertFalse(ResourceType.TRUCK.isAerial());
        assertFalse(ResourceType.VEHICLE_4X4.isAerial());
        assertTrue(ResourceType.AIRCRAFT.isAerial());
    }

    @Test
    void groundBasedAndAerialAreMutuallyExclusive() {
        for (ResourceType type : ResourceType.values()) {
            assertNotEquals(type.isGroundBased(), type.isAerial());
        }
    }

    @Test
    void valueOfSuccess() {
        assertEquals(ResourceType.BRIGADE, ResourceType.valueOf("BRIGADE"));
        assertEquals(ResourceType.TRUCK, ResourceType.valueOf("TRUCK"));
        assertEquals(ResourceType.VEHICLE_4X4, ResourceType.valueOf("VEHICLE_4X4"));
        assertEquals(ResourceType.AIRCRAFT, ResourceType.valueOf("AIRCRAFT"));
    }

    @Test
    void valueOfInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            ResourceType.valueOf("INVALID");
        });
    }
}
