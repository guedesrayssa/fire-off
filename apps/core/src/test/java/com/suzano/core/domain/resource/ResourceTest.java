package com.suzano.core.domain.resource;

import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para a classe Resource.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class ResourceTest {

    @Test
    void constructorWithIdSuccess() {
        Resource resource = new Resource("resource-1", ResourceType.UTILITY_VEHICLE);

        assertEquals("resource-1", resource.getId());
        assertEquals(ResourceType.UTILITY_VEHICLE, resource.getType());
        assertEquals(OperationalStatus.AVAILABLE, resource.getStatus());
        assertTrue(resource.getAverageSpeedKmh() > 0);
        assertTrue(resource.getMobilizationTimeMinutes() >= 0);
        assertNotNull(resource.getLastStatusChange());
    }

    @Test
    void constructorWithAutoIdSuccess() {
        Resource resource = new Resource(ResourceType.WATER_TRUCK);

        assertNotNull(resource.getId());
        assertFalse(resource.getId().isEmpty());
        assertEquals(ResourceType.WATER_TRUCK, resource.getType());
    }

    @Test
    void constructorWithTypeAndLocationSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Resource resource = new Resource(ResourceType.AIRPLANE, location);

        assertNotNull(resource.getId());
        assertEquals(ResourceType.AIRPLANE, resource.getType());
        assertEquals(location, resource.getLocation());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Resource resource = new Resource("1", ResourceType.UTILITY_VEHICLE);
            assertEquals(ResourceType.AIRPLANE, resource.getType());
        });
    }

    @Test
    void constructorFailsWithNullId() {
        assertThrows(NullPointerException.class, () -> {
            new Resource(null, ResourceType.UTILITY_VEHICLE);
        });
    }

    @Test
    void constructorFailsWithNullType() {
        assertThrows(NullPointerException.class, () -> {
            new Resource("id", null);
        });
    }

    @Test
    void gettersSuccess() {
        Resource resource = new Resource("2", ResourceType.WATER_TRUCK);
        resource.setName("Caminhao 01");
        resource.setLocation(new GeoPoint(-23.5, -46.6));

        assertEquals("2", resource.getId());
        assertEquals(ResourceType.WATER_TRUCK, resource.getType());
        assertEquals("Caminhao 01", resource.getName());
        assertNotNull(resource.getLocation());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Resource resource = new Resource("2", ResourceType.WATER_TRUCK);
            assertEquals(ResourceType.UTILITY_VEHICLE, resource.getType());
        });
    }

    @Test
    void settersSuccess() {
        Resource resource = new Resource("1", ResourceType.UTILITY_VEHICLE);

        resource.setName("Brigada Alpha");
        resource.setType(ResourceType.VEHICLE_4X4);
        resource.setLocation(new GeoPoint(-23.5, -46.6));

        assertEquals("Brigada Alpha", resource.getName());
        assertEquals(ResourceType.VEHICLE_4X4, resource.getType());
        assertNotNull(resource.getLocation());
    }

    @Test
    void setTypeFailsWithNull() {
        Resource resource = new Resource("1", ResourceType.UTILITY_VEHICLE);
        assertThrows(NullPointerException.class, () -> {
            resource.setType(null);
        });
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Resource resource = new Resource("1", ResourceType.UTILITY_VEHICLE);
            resource.setName("Nome X");
            assertEquals("Nome Y", resource.getName());
        });
    }

    @Test
    void dispatchSuccess() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);

        assertTrue(resource.isAvailable());
        resource.dispatch();
        assertEquals(OperationalStatus.DISPATCHED, resource.getStatus());
        assertFalse(resource.isAvailable());
        assertTrue(resource.isOperating());
    }

    @Test
    void dispatchFailsWhenNotAvailable() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);
        resource.setMaintenance();

        assertThrows(IllegalStateException.class, resource::dispatch);
    }

    @Test
    void arriveOnSiteSuccess() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);
        resource.dispatch();

        resource.arriveOnSite();
        assertEquals(OperationalStatus.ON_SITE, resource.getStatus());
    }

    @Test
    void arriveOnSiteFailsWhenNotDispatched() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);

        assertThrows(IllegalStateException.class, resource::arriveOnSite);
    }

    @Test
    void startReturnSuccess() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);
        resource.dispatch();
        resource.arriveOnSite();

        resource.startReturn();
        assertEquals(OperationalStatus.RETURNING, resource.getStatus());
    }

    @Test
    void startReturnFailsWhenNotOnSite() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);
        resource.dispatch();

        assertThrows(IllegalStateException.class, resource::startReturn);
    }

    @Test
    void returnToBaseSuccess() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);
        resource.dispatch();
        resource.arriveOnSite();
        resource.startReturn();

        resource.returnToBase();
        assertEquals(OperationalStatus.AVAILABLE, resource.getStatus());
        assertTrue(resource.isAvailable());
    }

    @Test
    void returnToBaseFailsWhenNotReturning() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);

        assertThrows(IllegalStateException.class, resource::returnToBase);
    }

    @Test
    void maintenanceAndOutOfServiceSuccess() {
        Resource resource = new Resource(ResourceType.UTILITY_VEHICLE);

        resource.setMaintenance();
        assertEquals(OperationalStatus.MAINTENANCE, resource.getStatus());
        assertTrue(resource.isUnavailable());

        resource.setOutOfService();
        assertEquals(OperationalStatus.OUT_OF_SERVICE, resource.getStatus());
        assertTrue(resource.isUnavailable());

        resource.setAvailable();
        assertEquals(OperationalStatus.AVAILABLE, resource.getStatus());
        assertTrue(resource.isAvailable());
    }

    @Test
    void estimateResponseTimeSuccess() {
        GeoPoint resourceLocation = new GeoPoint(-23.5, -46.6);
        GeoPoint destination = new GeoPoint(-23.6, -46.7);
        Resource resource = new Resource(ResourceType.WATER_TRUCK, resourceLocation);

        double responseTime = resource.estimateResponseTimeMinutes(destination);
        assertTrue(responseTime > 0);
    }

    @Test
    void estimateResponseTimeFailsWithoutLocation() {
        Resource resource = new Resource(ResourceType.WATER_TRUCK);
        GeoPoint destination = new GeoPoint(-23.5, -46.6);

        assertThrows(IllegalStateException.class, () -> {
            resource.estimateResponseTimeMinutes(destination);
        });
    }

    @Test
    void canReachWithinSuccess() {
        GeoPoint resourceLocation = new GeoPoint(-23.5, -46.6);
        GeoPoint nearbyDestination = new GeoPoint(-23.51, -46.61);
        Resource resource = new Resource(ResourceType.WATER_TRUCK, resourceLocation);

        assertTrue(resource.canReachWithin(nearbyDestination, 60)); // 1 hour
    }

    @Test
    void distanceToSuccess() {
        GeoPoint resourceLocation = new GeoPoint(-23.5505, -46.6333); // SP
        GeoPoint destination = new GeoPoint(-22.9068, -43.1729); // RJ
        Resource resource = new Resource(ResourceType.AIRPLANE, resourceLocation);

        double distance = resource.distanceTo(destination);
        assertTrue(distance > 350 && distance < 400); // ~360km
    }

    @Test
    void distanceToFailsWithoutLocation() {
        Resource resource = new Resource(ResourceType.WATER_TRUCK);
        GeoPoint destination = new GeoPoint(-23.5, -46.6);

        assertThrows(IllegalStateException.class, () -> {
            resource.distanceTo(destination);
        });
    }

    @Test
    void averageSpeedFromResourceType() {
        Resource brigade = new Resource(ResourceType.UTILITY_VEHICLE);
        Resource truck = new Resource(ResourceType.WATER_TRUCK);
        Resource aircraft = new Resource(ResourceType.AIRPLANE);

        assertEquals(ResourceType.UTILITY_VEHICLE.getAverageSpeedKmh(), brigade.getAverageSpeedKmh());
        assertEquals(ResourceType.WATER_TRUCK.getAverageSpeedKmh(), truck.getAverageSpeedKmh());
        assertEquals(ResourceType.AIRPLANE.getAverageSpeedKmh(), aircraft.getAverageSpeedKmh());
    }

    @Test
    void equalsAndHashCodeSuccess() {
        Resource resource1 = new Resource("same-id", ResourceType.UTILITY_VEHICLE);
        Resource resource2 = new Resource("same-id", ResourceType.WATER_TRUCK);
        Resource resource3 = new Resource("different-id", ResourceType.UTILITY_VEHICLE);

        assertEquals(resource1, resource2); // Same ID = equal
        assertEquals(resource1.hashCode(), resource2.hashCode());
        assertNotEquals(resource1, resource3);
    }
}
