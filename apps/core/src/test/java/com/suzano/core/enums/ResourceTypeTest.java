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
        assertEquals(6, ResourceType.values().length);
        assertNotNull(ResourceType.AIRPLANE);
        assertNotNull(ResourceType.HELICOPTER);
        assertNotNull(ResourceType.WATER_TRUCK);
        assertNotNull(ResourceType.VEHICLE_4X2);
        assertNotNull(ResourceType.UTILITY_VEHICLE);
        assertNotNull(ResourceType.VEHICLE_4X4);
    }

    @Test
    void displayNamesAreDefined() {
        assertEquals("Avião", ResourceType.AIRPLANE.getDisplayName());
        assertEquals("Helicóptero", ResourceType.HELICOPTER.getDisplayName());
        assertEquals("Caminhão-pipa", ResourceType.WATER_TRUCK.getDisplayName());
        assertEquals("Veículo 4x2", ResourceType.VEHICLE_4X2.getDisplayName());
        assertEquals("Veículo utilitário", ResourceType.UTILITY_VEHICLE.getDisplayName());
        assertEquals("Veículo 4x4", ResourceType.VEHICLE_4X4.getDisplayName());
    }

    @Test
    void speedsArePositive() {
        for (ResourceType type : ResourceType.values()) {
            assertTrue(type.getAverageSpeedKmh() > 0);
        }
    }

    @Test
    void speedsAreReasonable() {
        // Aeronaves são mais rápidas que veículos terrestres
        assertTrue(ResourceType.AIRPLANE.getAverageSpeedKmh() > ResourceType.HELICOPTER.getAverageSpeedKmh());
        assertTrue(ResourceType.HELICOPTER.getAverageSpeedKmh() > ResourceType.WATER_TRUCK.getAverageSpeedKmh());
    }

    @Test
    void mobilizationTimesAreNonNegative() {
        for (ResourceType type : ResourceType.values()) {
            assertTrue(type.getMobilizationTimeMinutes() >= 0);
        }
    }

    @Test
    void estimateTravelTimeMinutesSuccess() {
        double distance = 200.0; // Distância longa para que velocidade domine sobre mobilização

        double airplaneTime = ResourceType.AIRPLANE.estimateTravelTimeMinutes(distance);
        double helicopterTime = ResourceType.HELICOPTER.estimateTravelTimeMinutes(distance);
        double truckTime = ResourceType.WATER_TRUCK.estimateTravelTimeMinutes(distance);

        // Para distâncias longas (>100km), avião é mais rápido que helicóptero que é mais rápido que caminhão
        assertTrue(airplaneTime < helicopterTime);
        assertTrue(helicopterTime < truckTime);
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
        // VEHICLE_4X4: 50 km/h, 10 min mobilization
        // For 100km: 10 + (100/50)*60 = 10 + 120 = 130 min
        assertFalse(ResourceType.VEHICLE_4X4.canReachWithin(100.0, 30));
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
        assertTrue(ResourceType.VEHICLE_4X2.isGroundBased());
        assertFalse(ResourceType.AIRPLANE.isGroundBased());
        assertFalse(ResourceType.HELICOPTER.isGroundBased());
    }

    @Test
    void isAerialSuccess() {
        assertFalse(ResourceType.UTILITY_VEHICLE.isAerial());
        assertFalse(ResourceType.WATER_TRUCK.isAerial());
        assertFalse(ResourceType.VEHICLE_4X4.isAerial());
        assertFalse(ResourceType.VEHICLE_4X2.isAerial());
        assertTrue(ResourceType.AIRPLANE.isAerial());
        assertTrue(ResourceType.HELICOPTER.isAerial());
    }

    @Test
    void groundBasedAndAerialAreMutuallyExclusive() {
        for (ResourceType type : ResourceType.values()) {
            assertNotEquals(type.isGroundBased(), type.isAerial());
        }
    }

    @Test
    void valueOfSuccess() {
        assertEquals(ResourceType.AIRPLANE, ResourceType.valueOf("AIRPLANE"));
        assertEquals(ResourceType.HELICOPTER, ResourceType.valueOf("HELICOPTER"));
        assertEquals(ResourceType.WATER_TRUCK, ResourceType.valueOf("WATER_TRUCK"));
        assertEquals(ResourceType.VEHICLE_4X2, ResourceType.valueOf("VEHICLE_4X2"));
        assertEquals(ResourceType.UTILITY_VEHICLE, ResourceType.valueOf("UTILITY_VEHICLE"));
        assertEquals(ResourceType.VEHICLE_4X4, ResourceType.valueOf("VEHICLE_4X4"));
    }

    @Test
    void valueOfInvalidThrows() {
        assertThrows(IllegalArgumentException.class, () -> {
            ResourceType.valueOf("INVALID");
        });
    }
}
