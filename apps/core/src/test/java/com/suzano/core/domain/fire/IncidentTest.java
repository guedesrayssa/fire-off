package com.suzano.core.domain.fire;

import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.organization.ForestUnit;
import com.suzano.core.domain.organization.Nucleus;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ReportSource;
import com.suzano.core.enums.ResourceType;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes unitarios para a classe Incident.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class IncidentTest {

    private Farm createTestFarm() {
        ForestUnit forestUnit = new ForestUnit("UF Norte", "SP");
        Nucleus nucleus = new Nucleus("Nucleo A");
        Farm farm = new Farm("Fazenda A");

        forestUnit.addNucleus(nucleus);
        nucleus.addFarm(farm);

        return farm;
    }

    @Test
    void constructorSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertEquals(1, incident.getId());
        assertEquals(farm, incident.getFarm());
        assertEquals(-23.5, incident.getCenterLocation().latitude(), 0.0001);
        assertEquals(-46.6, incident.getCenterLocation().longitude(), 0.0001);
        assertEquals(IncidentStatus.OPEN, incident.getCurrentStatus());
        assertEquals(1, incident.getLevel());
        assertEquals(2.5, incident.getRiskFactor(), 0.0001);
        assertNotNull(incident.getCreatedAt());
        assertNull(incident.getSolvedAt());
        assertNotNull(incident.getReports());
        assertTrue(incident.getReports().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = createTestFarm();
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);
            assertEquals(2, incident.getId());
        });
    }

    @Test
    void constructorFailsWithNullFarm() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        assertThrows(NullPointerException.class, () -> {
            new Incident(1, null, location, IncidentStatus.OPEN, 1, 2.5);
        });
    }

    @Test
    void constructorFailsWithNullLocation() {
        Farm farm = createTestFarm();
        assertThrows(NullPointerException.class, () -> {
            new Incident(1, farm, null, IncidentStatus.OPEN, 1, 2.5);
        });
    }

    @Test
    void constructorFailsWithNullStatus() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        assertThrows(NullPointerException.class, () -> {
            new Incident(1, farm, location, null, 1, 2.5);
        });
    }

    @Test
    void gettersSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(2, farm, location, IncidentStatus.OPEN, 2, 3.5);

        assertEquals(2, incident.getId());
        assertEquals(farm, incident.getFarm());
        assertEquals(2, incident.getLevel());
        assertEquals(3.5, incident.getRiskFactor(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = createTestFarm();
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            Incident incident = new Incident(2, farm, location, IncidentStatus.OPEN, 2, 3.5);
            assertEquals(3, incident.getId());
        });
    }

    @Test
    void settersSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        incident.setLevel(3);
        incident.setRiskFactor(4.0);

        assertEquals(3, incident.getLevel());
        assertEquals(4.0, incident.getRiskFactor(), 0.0001);
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Farm farm = createTestFarm();
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);
            incident.setLevel(5);
            assertEquals(1, incident.getLevel());
        });
    }

    @Test
    void addReportSuccess() {
        Farm farm = createTestFarm();
        GeoPoint incidentLocation = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, incidentLocation, IncidentStatus.OPEN, 1, 2.5);

        GeoPoint reportLocation = new GeoPoint(-23.6, -46.7);
        FireReport report = new FireReport("r1", ReportSource.SATELLITE, reportLocation);

        incident.addReport(report);

        assertEquals(1, incident.getReports().size());
        assertEquals(report, incident.getReports().get(0));
        assertEquals(incident, report.getIncident());
    }

    @Test
    void addReportRecalculatesCenterLocation() {
        Farm farm = createTestFarm();
        GeoPoint initialLocation = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, initialLocation, IncidentStatus.OPEN, 1, 2.5);

        GeoPoint report1Location = new GeoPoint(-23.0, -46.0);
        GeoPoint report2Location = new GeoPoint(-24.0, -47.0);

        incident.addReport(new FireReport(ReportSource.SATELLITE, report1Location));
        incident.addReport(new FireReport(ReportSource.TOWER, report2Location));

        // Centro deve ser a media das localizacoes dos reports
        assertEquals(-23.5, incident.getCenterLocation().latitude(), 0.0001);
        assertEquals(-46.5, incident.getCenterLocation().longitude(), 0.0001);
    }

    @Test
    void resourceDemandSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        incident.setResourceDemand(ResourceType.UTILITY_VEHICLE, 3);
        incident.setResourceDemand(ResourceType.WATER_TRUCK, 2);
        incident.setResourceDemand(ResourceType.AIRPLANE, 1);

        assertEquals(3, incident.getResourceDemand(ResourceType.UTILITY_VEHICLE));
        assertEquals(2, incident.getResourceDemand(ResourceType.WATER_TRUCK));
        assertEquals(1, incident.getResourceDemand(ResourceType.AIRPLANE));
        assertEquals(0, incident.getResourceDemand(ResourceType.VEHICLE_4X4)); // Nao definido
        assertEquals(6, incident.getTotalResourceDemand());
    }

    @Test
    void setResourceDemandRemovesZeroQuantity() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        incident.setResourceDemand(ResourceType.UTILITY_VEHICLE, 3);
        assertEquals(3, incident.getResourceDemand(ResourceType.UTILITY_VEHICLE));

        incident.setResourceDemand(ResourceType.UTILITY_VEHICLE, 0);
        assertEquals(0, incident.getResourceDemand(ResourceType.UTILITY_VEHICLE));
        assertFalse(incident.getResourceDemands().containsKey(ResourceType.UTILITY_VEHICLE));
    }

    @Test
    void setResourceDemandFailsWithNegativeQuantity() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertThrows(IllegalArgumentException.class, () -> {
            incident.setResourceDemand(ResourceType.UTILITY_VEHICLE, -1);
        });
    }

    @Test
    void startResponseSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertEquals(IncidentStatus.OPEN, incident.getCurrentStatus());
        incident.startResponse();
        assertEquals(IncidentStatus.IN_PROGRESS, incident.getCurrentStatus());
    }

    @Test
    void startResponseFailsWhenNotOpen() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.IN_PROGRESS, 1, 2.5);

        assertThrows(IllegalStateException.class, () -> {
            incident.startResponse();
        });
    }

    @Test
    void changeStatusSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        incident.changeStatus(IncidentStatus.WAITING_OPERATOR);
        assertEquals(IncidentStatus.WAITING_OPERATOR, incident.getCurrentStatus());
        assertTrue(incident.getStatusHistory().containsKey(IncidentStatus.WAITING_OPERATOR));
    }

    @Test
    void changeStatusToSolvedSetsSolvedAt() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertNull(incident.getSolvedAt());
        incident.changeStatus(IncidentStatus.SOLVED);
        assertNotNull(incident.getSolvedAt());
    }

    @Test
    void isActiveSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);

        Incident openIncident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);
        Incident inProgressIncident = new Incident(2, farm, location, IncidentStatus.IN_PROGRESS, 1, 2.5);
        Incident solvedIncident = new Incident(3, farm, location, IncidentStatus.SOLVED, 1, 2.5);

        assertTrue(openIncident.isActive());
        assertTrue(inProgressIncident.isActive());
        assertFalse(solvedIncident.isActive());
    }

    @Test
    void getDurationSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertNotNull(incident.getDuration());
        assertTrue(incident.getDuration().toMillis() >= 0);
    }

    @Test
    void equalsAndHashCodeSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);

        Incident incident1 = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);
        Incident incident2 = new Incident(1, farm, new GeoPoint(-10.0, -40.0), IncidentStatus.SOLVED, 3, 5.0);
        Incident incident3 = new Incident(2, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertEquals(incident1, incident2); // Same ID = equal
        assertEquals(incident1.hashCode(), incident2.hashCode());
        assertNotEquals(incident1, incident3);
    }

    @Test
    void resolveFailsWhenNotSolved() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertThrows(IllegalStateException.class, incident::resolve);
    }

    @Test
    void changeStatusFailsWithNull() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertThrows(IllegalArgumentException.class, () -> {
            incident.changeStatus(null);
        });
    }

    @Test
    void addReportFailsWithNull() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertThrows(NullPointerException.class, () -> {
            incident.addReport(null);
        });
    }

    @Test
    void setResourceDemandFailsWithNullType() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertThrows(NullPointerException.class, () -> {
            incident.setResourceDemand(null, 5);
        });
    }

    @Test
    void setCurrentStatusSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        incident.setCurrentStatus(IncidentStatus.IN_PROGRESS);
        assertEquals(IncidentStatus.IN_PROGRESS, incident.getCurrentStatus());
    }

    @Test
    void getAllocatedResourcesSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertNotNull(incident.getAllocatedResources());
        assertTrue(incident.getAllocatedResources().isEmpty());
    }

    @Test
    void getEstimatedAreaHectaresSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        assertEquals(0.0, incident.getEstimatedAreaHectares(), 0.0001);
    }

    @Test
    void getDurationWithSolvedAtSuccess() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        incident.changeStatus(IncidentStatus.SOLVED);
        assertNotNull(incident.getDuration());
        assertTrue(incident.getDuration().toMillis() >= 0);
    }

    @Test
    void addDuplicateReportIgnored() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        FireReport report = new FireReport("r1", ReportSource.SATELLITE, location);
        incident.addReport(report);
        incident.addReport(report); // Duplicate

        assertEquals(1, incident.getReports().size());
    }

    @Test
    void changeStatusSameStatusNoOp() {
        Farm farm = createTestFarm();
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        Incident incident = new Incident(1, farm, location, IncidentStatus.OPEN, 1, 2.5);

        // changeStatus para o mesmo status nao deve alterar nada
        incident.changeStatus(IncidentStatus.OPEN);
        assertEquals(IncidentStatus.OPEN, incident.getCurrentStatus());
    }
}
