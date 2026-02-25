package com.suzano.core.domain.resource;

import static org.junit.jupiter.api.Assertions.*;

import com.suzano.core.enums.OperationalStatus;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe Resource.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class ResourceTest {

    @Test
    void constructorSuccess() {
        Resource resource = new Resource("1", ResourceType.BRIGADE);

        assertEquals("1", resource.getId());
        assertEquals(ResourceType.BRIGADE, resource.getType());
        assertEquals(OperationalStatus.AVAILABLE, resource.getStatus());
        assertTrue(resource.getSpeedKmh() > 0);
        assertTrue(resource.getMobilizationTimeMinutes() >= 0);
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Resource resource = new Resource("1", ResourceType.BRIGADE);
            assertEquals(ResourceType.AIRCRAFT, resource.getType());
        });
    }

    @Test
    void gettersSuccess() {
        Resource resource = new Resource("2", ResourceType.TRUCK);
        resource.setName("Caminhao 01");
        resource.setCrewSize(3);
        resource.setLocation(new GeoPoint(-23.5, -46.6));

        assertEquals("2", resource.getId());
        assertEquals(ResourceType.TRUCK, resource.getType());
        assertEquals("Caminhao 01", resource.getName());
        assertEquals(3, resource.getCrewSize());
        assertNotNull(resource.getLocation());
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Resource resource = new Resource("2", ResourceType.TRUCK);
            assertEquals(ResourceType.BRIGADE, resource.getType());
        });
    }

    @Test
    void settersSuccess() {
        Resource resource = new Resource("1", ResourceType.BRIGADE);

        resource.setName("Brigada Alpha");
        resource.setType(ResourceType.VEHICLE_4X4);
        resource.setSpeedKmh(80.0);
        resource.setMobilizationTimeMinutes(15);
        resource.setCrewSize(5);
        resource.setLocation(new GeoPoint(-23.5, -46.6));
        resource.setNotes("Equipe experiente");

        assertEquals("Brigada Alpha", resource.getName());
        assertEquals(ResourceType.VEHICLE_4X4, resource.getType());
        assertEquals(80.0, resource.getSpeedKmh(), 0.0001);
        assertEquals(15, resource.getMobilizationTimeMinutes());
        assertEquals(5, resource.getCrewSize());
        assertNotNull(resource.getLocation());
        assertEquals("Equipe experiente", resource.getNotes());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Resource resource = new Resource("1", ResourceType.BRIGADE);
            resource.setMobilizationTimeMinutes(30);
            assertEquals(10, resource.getMobilizationTimeMinutes());
        });
    }
}
