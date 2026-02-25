package com.suzano.core.domain.fire;

import static org.junit.jupiter.api.Assertions.*;

import com.suzano.core.domain.organization.Farm;
import com.suzano.core.domain.organization.ForestUnit;
import com.suzano.core.domain.organization.Nucleus;
import com.suzano.core.enums.IncidentLevel;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.ReportSource;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe Incident.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class IncidentTest {

    @Test
    void constructorSuccess() {
        Incident incident = new Incident("1", "Incendio A");

        assertEquals("1", incident.getId());
        assertEquals("Incendio A", incident.getName());
        assertEquals(IncidentStatus.OPEN, incident.getStatus());
        assertEquals(IncidentLevel.LOW, incident.getLevel());
        assertNotNull(incident.getStartedAt());
        assertNull(incident.getEndedAt());
        assertNull(incident.getFarm());
        assertNotNull(incident.getFireSpots());
        assertNotNull(incident.getReports());
        assertTrue(incident.getFireSpots().isEmpty());
        assertTrue(incident.getReports().isEmpty());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            Incident incident = new Incident("1", "Incendio A");
            assertEquals("Incendio B", incident.getName());
        });
    }

    @Test
    void gettersSuccess() {
        Incident incident = new Incident("2", "Incendio B");
        incident.setRiskFactor(3.5);

        assertEquals("2", incident.getId());
        assertEquals("Incendio B", incident.getName());
        assertEquals(3.5, incident.getRiskFactor(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            Incident incident = new Incident("2", "Incendio B");
            assertEquals("3", incident.getId());
        });
    }

    @Test
    void settersSuccess() {
        ForestUnit forestUnit = new ForestUnit("1", "UF Norte", "SP");
        Nucleus nucleus = new Nucleus("1", "Nucleo A");
        Farm farm = new Farm("1", "Fazenda A");

        forestUnit.addNucleus(nucleus);
        nucleus.addFarm(farm);

        Incident incident = new Incident("1", "Incendio A");
        incident.setName("Incendio B");
        incident.setLevel(IncidentLevel.HIGH);
        incident.setRiskFactor(4.0);
        incident.setFarm(farm);
        incident.setDescription("Incendio de grande proporcao");
        incident.setCenterLocation(new GeoPoint(-23.5, -46.6));

        GeoPoint fireLocation = new GeoPoint(-23.5, -46.6);
        FireSpot fireSpot = new FireSpot("f1", fireLocation);
        incident.addFireSpot(fireSpot);

        FireReport report = new FireReport("r1", ReportSource.SATELLITE, fireLocation);
        incident.addReport(report);

        assertEquals("Incendio B", incident.getName());
        assertEquals(IncidentLevel.HIGH, incident.getLevel());
        assertEquals(4.0, incident.getRiskFactor(), 0.0001);
        assertEquals(farm, incident.getFarm());
        assertEquals("Incendio de grande proporcao", incident.getDescription());
        assertNotNull(incident.getCenterLocation());
        assertEquals(1, incident.getFireSpots().size());
        assertEquals(1, incident.getReports().size());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            Incident incident = new Incident("1", "Incendio A");
            incident.setName("Incendio X");
            assertEquals("Incendio Y", incident.getName());
        });
    }
}
