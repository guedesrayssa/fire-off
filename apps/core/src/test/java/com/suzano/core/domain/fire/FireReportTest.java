package com.suzano.core.domain.fire;

import static org.junit.jupiter.api.Assertions.*;

import com.suzano.core.enums.ReportSource;
import com.suzano.core.geo.GeoPoint;
import org.junit.jupiter.api.Test;

/**
 * Testes unitarios para a classe FireReport.
 *
 * @author Grupo 04
 * @version 0.2
 * @since Sprint 2
 */
class FireReportTest {

    @Test
    void constructorWithIdSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireReport report = new FireReport("report-1", ReportSource.SATELLITE, location);

        assertEquals("report-1", report.getId());
        assertEquals(ReportSource.SATELLITE, report.getSource());
        assertEquals(-23.5, report.getReportedLocation().latitude(), 0.0001);
        assertEquals(-46.6, report.getReportedLocation().longitude(), 0.0001);
        assertNotNull(report.getReportedAt());
        assertFalse(report.isVerified());
        assertNull(report.getIncident());
        assertNull(report.getNotes());
    }

    @Test
    void constructorWithAutoIdSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireReport report = new FireReport(ReportSource.TOWER, location);

        assertNotNull(report.getId());
        assertFalse(report.getId().isEmpty());
        assertEquals(ReportSource.TOWER, report.getSource());
    }

    @Test
    void constructorFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            FireReport report = new FireReport("1", ReportSource.SATELLITE, location);
            assertEquals(ReportSource.TOWER, report.getSource());
        });
    }

    @Test
    void constructorFailsWithNullId() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        assertThrows(NullPointerException.class, () -> {
            new FireReport(null, ReportSource.SATELLITE, location);
        });
    }

    @Test
    void constructorFailsWithNullSource() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        assertThrows(NullPointerException.class, () -> {
            new FireReport("id", null, location);
        });
    }

    @Test
    void constructorFailsWithNullLocation() {
        assertThrows(NullPointerException.class, () -> {
            new FireReport("id", ReportSource.SATELLITE, null);
        });
    }

    @Test
    void gettersSuccess() {
        GeoPoint location = new GeoPoint(-10.0, -40.0);
        FireReport report = new FireReport("2", ReportSource.TOWER, location);

        assertEquals("2", report.getId());
        assertEquals(ReportSource.TOWER, report.getSource());
        assertEquals(-10.0, report.getReportedLocation().latitude(), 0.0001);
        assertEquals(-40.0, report.getReportedLocation().longitude(), 0.0001);
    }

    @Test
    void gettersFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-10.0, -40.0);
            FireReport report = new FireReport("2", ReportSource.TOWER, location);
            assertEquals(ReportSource.SATELLITE, report.getSource());
        });
    }

    @Test
    void settersSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireReport report = new FireReport("1", ReportSource.SATELLITE, location);

        report.setSource(ReportSource.TOWER);
        report.setReportedLocation(new GeoPoint(-24.0, -47.0));
        report.setNotes("Foco confirmado visualmente");
        report.verify();

        assertEquals(ReportSource.TOWER, report.getSource());
        assertEquals(-24.0, report.getReportedLocation().latitude(), 0.0001);
        assertEquals(-47.0, report.getReportedLocation().longitude(), 0.0001);
        assertEquals("Foco confirmado visualmente", report.getNotes());
        assertTrue(report.isVerified());
    }

    @Test
    void settersFailure() {
        assertThrows(AssertionError.class, () -> {
            GeoPoint location = new GeoPoint(-23.5, -46.6);
            FireReport report = new FireReport("1", ReportSource.SATELLITE, location);
            report.setSource(ReportSource.PATROL);
            assertEquals(ReportSource.SATELLITE, report.getSource());
        });
    }

    @Test
    void setSourceFailsWithNull() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireReport report = new FireReport("report-1", ReportSource.SATELLITE, location);

        assertThrows(NullPointerException.class, () -> {
            report.setSource(null);
        });
    }

    @Test
    void setLocationFailsWithNull() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireReport report = new FireReport("report-1", ReportSource.SATELLITE, location);

        assertThrows(NullPointerException.class, () -> {
            report.setReportedLocation(null);
        });
    }

    @Test
    void verifySuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireReport report = new FireReport("report-1", ReportSource.SATELLITE, location);

        assertFalse(report.isVerified());
        report.verify();
        assertTrue(report.isVerified());
    }

    @Test
    void isAutomatedSourceSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);

        FireReport satelliteReport = new FireReport(ReportSource.SATELLITE, location);
        FireReport sensorReport = new FireReport(ReportSource.SENSOR, location);
        FireReport towerReport = new FireReport(ReportSource.TOWER, location);
        FireReport patrolReport = new FireReport(ReportSource.PATROL, location);

        assertTrue(satelliteReport.isAutomatedSource());
        assertTrue(sensorReport.isAutomatedSource());
        assertFalse(towerReport.isAutomatedSource());
        assertFalse(patrolReport.isAutomatedSource());
    }

    @Test
    void isHumanSourceSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);

        FireReport towerReport = new FireReport(ReportSource.TOWER, location);
        FireReport patrolReport = new FireReport(ReportSource.PATROL, location);
        FireReport citizenReport = new FireReport(ReportSource.CITIZEN, location);
        FireReport satelliteReport = new FireReport(ReportSource.SATELLITE, location);

        assertTrue(towerReport.isHumanSource());
        assertTrue(patrolReport.isHumanSource());
        assertTrue(citizenReport.isHumanSource());
        assertFalse(satelliteReport.isHumanSource());
    }

    @Test
    void distanceToSuccess() {
        GeoPoint location1 = new GeoPoint(-23.5505, -46.6333); // Sao Paulo
        GeoPoint location2 = new GeoPoint(-22.9068, -43.1729); // Rio de Janeiro

        FireReport report1 = new FireReport(ReportSource.SATELLITE, location1);
        FireReport report2 = new FireReport(ReportSource.SATELLITE, location2);

        double distance = report1.distanceTo(report2);
        assertTrue(distance > 350 && distance < 400); // ~360km entre SP e RJ
    }

    @Test
    void equalsAndHashCodeSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireReport report1 = new FireReport("same-id", ReportSource.SATELLITE, location);
        FireReport report2 = new FireReport("same-id", ReportSource.TOWER, new GeoPoint(-10.0, -40.0));
        FireReport report3 = new FireReport("different-id", ReportSource.SATELLITE, location);

        assertEquals(report1, report2); // Same ID = equal
        assertEquals(report1.hashCode(), report2.hashCode());
        assertNotEquals(report1, report3);
    }
}
