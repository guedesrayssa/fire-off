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
    void constructorSuccess() {
        GeoPoint location = new GeoPoint(-23.5, -46.6);
        FireReport report = new FireReport("1", ReportSource.SATELLITE, location);

        assertEquals("1", report.getId());
        assertEquals(ReportSource.SATELLITE, report.getSource());
        assertEquals(-23.5, report.getReportedLocation().latitude(), 0.0001);
        assertEquals(-46.6, report.getReportedLocation().longitude(), 0.0001);
        assertNotNull(report.getReportedAt());
        assertFalse(report.isVerified());
        assertNull(report.getIncident());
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
        report.setConfidence(0.95);
        report.setRawData("dados brutos de camera");
        report.setReporterName("Joao Silva");
        report.setReporterContact("11999999999");
        report.setNotes("Foco confirmado visualmente");
        report.verify();

        assertEquals(ReportSource.TOWER, report.getSource());
        assertEquals(-24.0, report.getReportedLocation().latitude(), 0.0001);
        assertEquals(-47.0, report.getReportedLocation().longitude(), 0.0001);
        assertEquals(0.95, report.getConfidence(), 0.0001);
        assertEquals("dados brutos de camera", report.getRawData());
        assertEquals("Joao Silva", report.getReporterName());
        assertEquals("11999999999", report.getReporterContact());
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
}
